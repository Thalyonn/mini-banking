package com.htd.banking.services;

import com.htd.banking.exception.*;
import com.htd.banking.model.Account;
import com.htd.banking.model.User;
import com.htd.banking.repository.AccountRepository;
import com.htd.banking.repository.UserRepository;
import com.htd.banking.utility.AccountNumberGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService implements com.htd.banking.interfaces.AccountService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    public AccountService(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    //auto generate an account number and create account
    @Transactional
    public Account createAccount(User user) {
        //check if user exists first
        User currentUser = userRepository.findById(user.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        String generatedAccNumber = AccountNumberGenerator
                .generateAccountNumber(currentUser.getUserId());
        return createAccount(user, generatedAccNumber);
    }

    @Override
    @Transactional
    public Account createAccount(User user, String accountNumber) {
        //check if user exists first
        User currentUser = userRepository.findById(user.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found")); //not externalized
        //check if account already exists
        accountRepository.findByAccountNumber(accountNumber)
                .ifPresent(
                        acc -> {
                            throw new AccountAlreadyExistsException
                                    ("Account number already exists: " + accountNumber);
                        });

        //create the account and save to repo
        Account newAccount = new Account();
        newAccount.setAccountNumber(accountNumber);
        newAccount.setUser(currentUser);
        newAccount.setBalance(BigDecimal.ZERO);
        return accountRepository.save(newAccount);

    }

    @Transactional(readOnly = true)
    public BigDecimal getBalance(String accountNumber, UserDetails userDetails) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFound("Account not found"));

        //check if user owns the account OR is an admin
        boolean isOwner = account.getUser().getUsername().equals(userDetails.getUsername());
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        if (!isOwner && !isAdmin) {
            throw new UnauthorizedAccessException("You do not have permission to view this account");
        }

        return account.getBalance();
    }


    @Override
    @Transactional(readOnly = true)
    public BigDecimal getBalance(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFound("Account not found"));


        return account.getBalance();
    }

    @Override
    @Transactional
    public Account updateBalance(String accountNumber, BigDecimal newBalance) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFound("Account not found"));
        // **add verifications for balance here**
        account.setBalance(newBalance);
        return accountRepository.save(account);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Account> getAllAccounts(Pageable pageable) {
        return accountRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Account> getAccountsByUser(Long userId) {
        User currentUser = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        return accountRepository.findByUser(currentUser);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Account> getAccountsByUser(Long userId, Pageable pageable) {
        User currentUser = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        return accountRepository.findByUser(currentUser, pageable);
    }

    @Override
    public Account getAccountById(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFound("Account not found"));

    }

    @Override
    public Account getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFound("Account not found"));

    }

    @Deprecated(forRemoval = true)
    @Transactional
    public Account deposit(String accountNumber, BigDecimal amount, UserDetails userDetails) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFound("Account not found"));

        //verify ownership
        if (!account.getUser().getUsername().equals(userDetails.getUsername())) {
            throw new UnauthorizedAccessException("You do not own this account");
        }

        BigDecimal newBalance = account.getBalance().add(amount);
        return updateBalance(accountNumber, newBalance);
    }

    @Deprecated(forRemoval = true)
    @Transactional
    public Account withdraw(String accountNumber, BigDecimal amount, UserDetails userDetails) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFound("Account not found"));

        //verify ownership
        if (!account.getUser().getUsername().equals(userDetails.getUsername())) {
            throw new UnauthorizedAccessException("You do not own this account");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Not enough funds to withdraw " + amount);
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);
        return updateBalance(accountNumber, newBalance);
    }


}
