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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/api")
public class TransactionController {
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/transactions/{accountNumber}")
    public ResponseEntity<List<Transaction>> showAllCustomerTransactions(String accountNumber){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        try{
            return ResponseEntity.ok(transactionService.getTransactionsByAccount(accountNumber));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/transactions/transfer")
    public ResponseEntity<Transaction> transferFunds(@RequestParam("sender") String senderAccount, @RequestParam("receiver") String receiverAccount,
                                                     @RequestParam("amount")BigDecimal amount, @RequestParam(name="description",required = false) String description){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        try{
            return ResponseEntity.ok(transactionService.transferFunds(senderAccount,receiverAccount,amount,description));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    @PostMapping("/transactions/deposit")
    public ResponseEntity<Transaction> depositFunds(@RequestParam("account") String account,
                                                     @RequestParam("amount")BigDecimal amount, @RequestParam(name="description",required = false) String description){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        try{
            return ResponseEntity.ok(transactionService.deposit(account,amount,description));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    @PostMapping("/transactions/withdraw")
    public ResponseEntity<Transaction> withdrawFunds(@RequestParam("account") String account,
                                                    @RequestParam("amount")BigDecimal amount, @RequestParam(name="description",required = false) String description){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        try{
            return ResponseEntity.ok(transactionService.withdraw(account,amount,description));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
