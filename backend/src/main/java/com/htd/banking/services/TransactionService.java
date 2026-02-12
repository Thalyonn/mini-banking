package com.htd.banking.services;

import com.htd.banking.exception.InsufficientBalanceException;
import com.htd.banking.exception.NegativeAmountException;
import com.htd.banking.model.Account;
import com.htd.banking.model.Transaction;
import com.htd.banking.repository.AccountRepository;
import com.htd.banking.repository.TransactionRepository;
import com.htd.banking.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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
    public Transaction transferFunds(String senderAccount, String receiverAccount, BigDecimal amount, String description){
        AccountService accountService =new AccountService(accountRepository,userRepository);

        Account accountSender = accountService.getAccountByNumber(senderAccount);
        Account accountReceiver = accountService.getAccountByNumber(receiverAccount);

        if (amount.compareTo(BigDecimal.ZERO) >0) {

            BigDecimal senderBalance = accountService.getBalance(senderAccount);
            BigDecimal receiverBalance = accountService.getBalance(receiverAccount);
            if(senderBalance.compareTo(amount)>=0){
                accountService.updateBalance(senderAccount,senderBalance.subtract(amount));
                accountService.updateBalance(receiverAccount,senderBalance.add(amount));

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
            throw new NegativeAmountException("Amount cannot be a negative number");
        }
    }


    @Override
    public List<Transaction> getTransactionsByAccount(String accountNumber){
        return transactionRepository.findByAccountNumber(accountNumber);
    }
    @Override
    public Page<Transaction> getTransactionsByAccount(String accountNumber, Pageable pageable){
        return transactionRepository.findByAccountNumber(accountNumber,pageable);

    }
    @Override
    public List<Transaction> getAllTransactions(){
        return transactionRepository.findAll();
    }
    @Override
    public Page<Transaction> getAllTransactions(Pageable pageable){
        return transactionRepository.findAll(pageable);
    }
}
