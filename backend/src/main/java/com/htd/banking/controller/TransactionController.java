package com.htd.banking.controller;

import com.htd.banking.model.Transaction;
import com.htd.banking.repository.AccountRepository;
import com.htd.banking.repository.TransactionRepository;
import com.htd.banking.repository.UserRepository;
import com.htd.banking.services.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class TransactionController {
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/api/transactions/{accountNumber}")
    public ResponseEntity<List<Transaction>> showAllCustomerTransactions(String accountNumber){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        try{
            return ResponseEntity.ok(transactionService.getTransactionsByAccount(accountNumber));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
