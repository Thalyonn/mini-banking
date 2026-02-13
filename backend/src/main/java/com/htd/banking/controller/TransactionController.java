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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/api/transactions")
public class TransactionController {
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private UserRepository userRepository;

    /**
     * Gets all transactions where the account number was either receiver or sender
     * */
    @GetMapping("acct/all/{accountNumber}")
    public ResponseEntity<List<Transaction>> showAllAccountTransactions(String accountNumber){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        try{
            return ResponseEntity.ok(transactionService.getTransactionsByAccount(accountNumber));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    @GetMapping("/acct/{accountNumber}")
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
    @GetMapping("/user")
    public ResponseEntity<List<Transaction>> showAllUserTransactions(Long userId){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        try{
            return ResponseEntity.ok(transactionService.getAllTransactionByUser(userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    /**
     * Controller that will trigger the transferFunds
     * */
    @PostMapping("/transfer")
    public ResponseEntity<?> transferFunds(@RequestParam("sender") String senderAccount, @RequestParam("receiver") String receiverAccount,
                                                     @RequestParam("amount")BigDecimal amount, @RequestParam(name="description",required = false) String description,
                                                     @AuthenticationPrincipal UserDetails userDetails){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        try{
            return ResponseEntity.ok(transactionService.transferFunds(senderAccount,receiverAccount,amount,description,userDetails));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    @PostMapping("/deposit")
    public ResponseEntity<Transaction> depositFunds(@RequestParam("account") String account, @RequestParam("amount")BigDecimal amount,
                                                    @RequestParam(name="description",required = false) String description, @AuthenticationPrincipal UserDetails userDetails){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        try{
            return ResponseEntity.ok(transactionService.deposit(account,amount,description,userDetails));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    /**
     * Endpoint for withdrawing from an account
     * */
    @PostMapping("/withdraw")
    public ResponseEntity<Transaction> withdrawFunds(@RequestParam("account") String account, @RequestParam("amount")BigDecimal amount,
                                                     @RequestParam(name="description",required = false) String description, @AuthenticationPrincipal UserDetails userDetails){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        try{
            return ResponseEntity.ok(transactionService.withdraw(account,amount,description,userDetails));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Controller to retrieve all paged transactions viewed by thr admin page
     * */
    @PreAuthorize("hasRole('ADMIN')")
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
    @PreAuthorize("hasRole('ADMIN')")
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
