package com.htd.banking.services;

import com.htd.banking.exception.InsufficientBalanceException;
import com.htd.banking.exception.NegativeAmountException;
import com.htd.banking.exception.UnauthorizedAccessException;
import com.htd.banking.model.Account;
import com.htd.banking.model.Transaction;
import com.htd.banking.model.User;
import com.htd.banking.repository.AccountRepository;
import com.htd.banking.repository.TransactionRepository;
import com.htd.banking.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
@Service
public class TransactionService implements com.htd.banking.interfaces.TransactionService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public TransactionService(AccountRepository accountRepository, TransactionRepository transactionRepository,UserRepository userRepository){
        this.accountRepository =accountRepository;
        this.transactionRepository =transactionRepository;
        this.userRepository =userRepository;
    }
    @Override
    @Transactional
    public Transaction transferFunds(String senderAccount, String receiverAccount, BigDecimal amount, String description,UserDetails userDetails){
        AccountService accountService =new AccountService(accountRepository,userRepository);

        Account accountSender = accountService.getAccountByNumber(senderAccount);
        Account accountReceiver = accountService.getAccountByNumber(receiverAccount);
        if (!accountSender.getUser().getUsername().equals(userDetails.getUsername())) {
            throw new UnauthorizedAccessException("You do not own this account");
        }
        if (amount.compareTo(BigDecimal.ZERO) >0) {

            BigDecimal senderBalance = accountService.getBalance(senderAccount);
            BigDecimal receiverBalance = accountService.getBalance(receiverAccount);

            if(senderBalance.compareTo(amount)>=0){
                accountService.updateBalance(senderAccount,senderBalance.subtract(amount));
                accountService.updateBalance(receiverAccount,receiverBalance.add(amount));

                Transaction transaction = new Transaction();
                transaction.setSenderAccount(accountSender);
                transaction.setReceiverAccount(accountReceiver);
                transaction.setAmount(amount);
                transaction.setDescription(description);
                transaction.setTimestamp(LocalDateTime.now());
                transactionRepository.save(transaction);
                return transaction;

            }else{
                throw new InsufficientBalanceException("Sender has insufficient balance");
            }

        } else {
            throw new NegativeAmountException("Amount cannot be Greater than or Equal to zero");
        }
    }

    public Transaction withdraw(String accountNumber, BigDecimal amount, String description, UserDetails userDetails){
        //Account number is losing money
        AccountService accountService =new AccountService(accountRepository,userRepository);
        Account account = accountService.getAccountByNumber(accountNumber);
        if (!account.getUser().getUsername().equals(userDetails.getUsername())) {
            throw new UnauthorizedAccessException("You do not own this account");
        }
        if (amount.compareTo(BigDecimal.ZERO) <=0)
            throw new NegativeAmountException("Amount cannot be Greater than or Equal to zero");
        BigDecimal balance = accountService.getBalance(accountNumber);
        if(balance.compareTo(amount)<0){
            throw new InsufficientBalanceException("Insufficient balance to withdraw");
        }
        accountService.updateBalance(accountNumber,balance.subtract(amount));
        Transaction transaction = new Transaction();
        transaction.setSenderAccount(account);
        transaction.setReceiverAccount(null);
        transaction.setAmount(amount);
        transaction.setDescription(description);
        transaction.setTimestamp(LocalDateTime.now());
        transactionRepository.save(transaction);
        return transaction;

    }
    public Transaction deposit(String accountNumber, BigDecimal amount, String description, UserDetails userDetails){
        //accountNumber is gaining money
        AccountService accountService =new AccountService(accountRepository,userRepository);
        Account account = accountService.getAccountByNumber(accountNumber);
        if (!account.getUser().getUsername().equals(userDetails.getUsername())) {
            throw new UnauthorizedAccessException("You do not own this account");
        }
        if (amount.compareTo(BigDecimal.ZERO) <=0)
            throw new NegativeAmountException("Amount cannot be Greater than or Equal to zero");
        BigDecimal balance = accountService.getBalance(accountNumber);

        accountService.updateBalance(accountNumber,balance.add(amount));
        Transaction transaction = new Transaction();
        transaction.setSenderAccount(null);
        transaction.setReceiverAccount(account);
        transaction.setAmount(amount);
        transaction.setDescription(description);
        transaction.setTimestamp(LocalDateTime.now());
        transactionRepository.save(transaction);

        return transaction;
    }
    @Override
    public List<Transaction> getTransactionsByAccount(String accountNumber){
        List<Transaction> transactions = transactionRepository.findByAccountNumber(accountNumber);
        transactions.sort(Comparator.comparing(Transaction::getTimestamp).reversed());

        return transactions;
    }
    @Override
    public Page<Transaction> getTransactionsByAccount(String accountNumber, Pageable pageable){

        return transactionRepository.findByAccountNumber(accountNumber,pageable);

    }

    @Override
    public List<Transaction> getAllTransactionByUser(Long userId){
        AccountService accountService =new AccountService(accountRepository,userRepository);
        List <Account> userAccounts= accountService.getAccountsByUser(userId);
        List <Transaction> userTransaction = new ArrayList<>();
        for(Account account:userAccounts){
            userTransaction.addAll(getTransactionsByAccount(account.getAccountNumber()));
        }
        userTransaction.sort(Comparator.comparing(Transaction::getTimestamp).reversed());

        return userTransaction;
    }

    @Override
    public List<Transaction> getAllTransactions(){
        return transactionRepository.findAll();
    }
    @Override
    public Page<Transaction> getAllTransactions(Pageable pageable){
        return transactionRepository.findAll(pageable);
    }
    @Override
    public List<Transaction> getAllTransactionByUser(Long userId){
        AccountService accountService =new AccountService(accountRepository,userRepository);
        List <Account> userAccounts= accountService.getAccountsByUser(userId);
        List <Transaction> userTransaction = new ArrayList<>();
        for(Account account:userAccounts){
            userTransaction.addAll(getTransactionsByAccount(account.getAccountNumber()));
        }
        userTransaction.sort(Comparator.comparing(Transaction::getTimestamp).reversed());

        return userTransaction;
    }
}
