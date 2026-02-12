package com.htd.banking.services;

import com.htd.banking.model.Account;
import com.htd.banking.model.Transaction;
import com.htd.banking.repository.AccountRepository;
import com.htd.banking.repository.TransactionRepository;
import com.htd.banking.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class TransactionService implements com.htd.banking.interfaces.TransactionService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    private TransactionService(AccountRepository accountRepository, TransactionRepository transactionRepository){
        this.accountRepository =accountRepository;
        this.transactionRepository =transactionRepository;
    }
    @Override
    @Transactional
    public Transaction transferFunds(String senderAccount, String receiverAccount, BigDecimal amount, String description){
        Optional<Account> accountSenderOpt = accountRepository.findByAccountNumber(senderAccount);
        Optional<Account> accountReceiverOpt = accountRepository.findByAccountNumber(receiverAccount);


        if (accountSenderOpt.isPresent() & accountReceiverOpt.isPresent()) {
            if (amount.compareTo(BigDecimal.ZERO) >0) {
                Account accountSender = accountSenderOpt.get();
                Account accountReceiver = accountSenderOpt.get();

                BigDecimal senderBalance = accountSender.getBalance();
                BigDecimal receiverBalance = accountReceiver.getBalance();
                if(senderBalance.compareTo(amount)>=0){
                    accountSender.setBalance(senderBalance.subtract(amount));
                    accountReceiver.setBalance(receiverBalance.add(amount));

                    accountRepository.save(accountSender);
                    accountRepository.save(accountReceiver);

                    Transaction transaction = new Transaction();
                    transaction.setSenderAccount(accountSender);
                    transaction.setReceiverAccount(accountReceiver);
                    transaction.setAmount(amount);
                    transactionRepository.save(transaction);
                    return transaction;
                }else{
                    //throw new Exception("Sender has insufficient balance")
                    return null;
                }

            } else {
                //throw new Exception("Amount should be a positive number");
                return null;
            }
        } else{
            //if (accountReceiver==null)
                //throw new Exception("Receiver account number does not exist");
            //else throw new Exception("Sender account number does not exist");
                return null;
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
