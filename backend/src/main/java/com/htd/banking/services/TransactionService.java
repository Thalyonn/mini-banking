package com.htd.banking.services;

import com.htd.banking.exception.InsufficientBalanceException;
import com.htd.banking.exception.InvalidSenderReceiverException;
import com.htd.banking.exception.NegativeAmountException;
import com.htd.banking.exception.UnauthorizedAccessException;
import com.htd.banking.model.Account;
import com.htd.banking.model.Transaction;
import com.htd.banking.dto.TransactionDto;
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
    /**
     * Service that processes the transferring of funds
     * @param senderAccount account number of the sender
     * @param receiverAccount account number of the receiver
     * @param amount the amount that is being transferred
     * @param description the description or remarks the sender may want to attach to transaction
     * @param userDetails used to authenticate that the sender account belong to the logged in user
     * */
    @Override
    @Transactional
    public Transaction transferFunds(String senderAccount, String receiverAccount, BigDecimal amount, String description,UserDetails userDetails) {
        AccountService accountService =new AccountService(accountRepository,userRepository);
        if(senderAccount.equalsIgnoreCase(receiverAccount))
            throw new InvalidSenderReceiverException("Sender and Receiver account cannot be the same!");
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
    /**
     * Method service for processing a withdrawal
     * @param accountNumber the account number that the money will be withdrawn from
     * @param amount the amount that is being withdrawn
     * @param description the description or remarks the sender may want to attach to transaction
     * @param userDetails used to authenticate that the sender account belong to the logged in user
     * */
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
    /**
     * Method service for processing a deposit
     * @param accountNumber the account number that the money will be withdrawn from
     * @param amount the amount that is being deposited
     * @param description the description or remarks the sender may want to attach to transaction
     * @param userDetails used to authenticate that the sender account belong to the logged in user
     * */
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
    /**
     * Gets all transactions related to the given account number regardless if they are the sender or receiver
     * @param accountNumber  the account number being filtered through
     * @param pageable object used to query and ensure pagination
     * */
    @Override
    public Page<TransactionDto> getTransactionsByAccount(String accountNumber, Pageable pageable){

        Page<Transaction> transactions = transactionRepository.findByAccountNumber(accountNumber,pageable);
        Page<TransactionDto> transactionDtosPage = transactions.map(transaction -> {
            TransactionDto dto = new TransactionDto(transaction);
            return dto;
        });
        return transactionDtosPage;

    }
    /**
     * Gets all transactions in the database
     * */
    @Override
    public Page<TransactionDto> getAllTransactions(Pageable pageable){

        Page<Transaction> transactions= transactionRepository.findAll(pageable);

        Page<TransactionDto> transactionDtosPage = transactions.map(transaction -> {
            TransactionDto dto = new TransactionDto(transaction);
            return dto;
        });
        return transactionDtosPage;
    }
    /**
     * Gets all the user's transactions across all their accounts
     * @param userId user being queried
     * */
    public Page<TransactionDto> getAllTransactionByUser(Long userId, Pageable pageable){
        Page <Transaction> transactions = transactionRepository.findAllByUserId(userId,pageable);
        Page<TransactionDto> transactionDtosPage = transactions.map(transaction -> {
            TransactionDto dto = new TransactionDto(transaction);
            return dto;
        });
        return transactionDtosPage;
    }
}
