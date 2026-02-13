package com.htd.banking.controller;

import com.htd.banking.model.Transaction;
import com.htd.banking.repository.AccountRepository;
import com.htd.banking.repository.TransactionRepository;
import com.htd.banking.repository.UserRepository;
import com.htd.banking.services.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/api/transactions")
public class TransactionController {
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/all/{accountNumber}")
    public ResponseEntity<List<Transaction>> showAllAccountTransactions(String accountNumber){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        try{
            return ResponseEntity.ok(transactionService.getTransactionsByAccount(accountNumber));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    @GetMapping("/{accountNumber}")
    public ResponseEntity<Page<Transaction>> showAllAccountTransactionsPaged(@RequestParam(defaultValue = "0") int page,
                                                                             @RequestParam(defaultValue = "5") int size,String accountNumber){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        Pageable pageable = PageRequest.of(page, size);

        try{
            return ResponseEntity.ok(transactionService.getTransactionsByAccount(accountNumber,pageable));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transferFunds(@RequestParam("sender") String senderAccount, @RequestParam("receiver") String receiverAccount,
                                                     @RequestParam("amount")BigDecimal amount, @RequestParam(name="description",required = false) String description){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        try{
            return ResponseEntity.ok(transactionService.transferFunds(senderAccount,receiverAccount,amount,description));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    @PostMapping("/deposit")
    public ResponseEntity<Transaction> depositFunds(@RequestParam("account") String account,
                                                     @RequestParam("amount")BigDecimal amount, @RequestParam(name="description",required = false) String description){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        try{
            return ResponseEntity.ok(transactionService.deposit(account,amount,description));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    /**
     * Endpoint for withdrawing from an account
     * */
    @PostMapping("/withdraw")
    public ResponseEntity<Transaction> withdrawFunds(@RequestParam("account") String account,
                                                    @RequestParam("amount")BigDecimal amount, @RequestParam(name="description",required = false) String description){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        try{
            return ResponseEntity.ok(transactionService.withdraw(account,amount,description));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    //admin sides
    /**
     * Controller to retrieve all paged transactions viewed by thr admin page
     * */
    @GetMapping("/admin")
    public ResponseEntity<Page<Transaction>> showAllTransactionsAdminPaged(@RequestParam(defaultValue = "0") int page,
                                                                      @RequestParam(defaultValue = "4") int size){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        Pageable pageable = PageRequest.of(page, size);

        try{
            return ResponseEntity.ok(transactionService.getAllTransactions(pageable));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    /**
     * view all unpaged
     * */
    @GetMapping("/admin/all")
    public ResponseEntity<List<Transaction>> showAllTransactionsAdmin(){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);

        try{
            return ResponseEntity.ok(transactionService.getAllTransactions());
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
