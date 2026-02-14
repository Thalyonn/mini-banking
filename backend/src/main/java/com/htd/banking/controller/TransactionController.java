package com.htd.banking.controller;

import com.htd.banking.dto.TransactionDto;
import com.htd.banking.model.Account;
import com.htd.banking.model.Transaction;
import com.htd.banking.model.User;
import com.htd.banking.repository.AccountRepository;
import com.htd.banking.repository.TransactionRepository;
import com.htd.banking.repository.UserRepository;
import com.htd.banking.services.AccountService;
import com.htd.banking.services.TransactionService;
import com.htd.banking.services.UserService;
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
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/api/transactions")
public class TransactionController {
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private UserRepository userRepository;


    private final UserService userService;
    public TransactionController(UserService userService) {
        this.userService = userService;

    }
    /**
     * Gets all transactions where the account number was either receiver or sender
     * */
    @GetMapping("acct/all/{accountNumber}")
    public ResponseEntity<List<TransactionDto>> showAllAccountTransactions(@PathVariable("accountNumber")String accountNumber){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        try{
            return ResponseEntity.ok(transactionService.getTransactionsByAccount(accountNumber));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    /**
     * Gets all Paged transactions where the account number was either receiver or sender
     * */
    @GetMapping("/acct/{accountNumber}")
    public ResponseEntity<Page<TransactionDto>> showAllAccountTransactionsPaged(@RequestParam(defaultValue = "0") int page,
                                                                             @RequestParam(defaultValue = "5") int size, @PathVariable("accountNumber")String accountNumber){
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        Pageable pageable = PageRequest.of(page, size);

        try{
            return ResponseEntity.ok(transactionService.getTransactionsByAccount(accountNumber,pageable));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    /**
     * Get all Paged transactions that are connected to all the user's accounts
     * */
    @GetMapping("/user")
    public ResponseEntity<Page<TransactionDto>> showAllUserTransactions(@RequestParam(defaultValue = "0") int page,
                                                                        @RequestParam(defaultValue = "5") int size, @AuthenticationPrincipal UserDetails userDetails){
        Pageable pageable = PageRequest.of(page, size);
        AccountService accountService =new AccountService(accountRepository,userRepository);
        if (userDetails == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        Optional<User> user = userService.getUserByUsername(userDetails.getUsername());
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        TransactionService transactionService =new TransactionService(accountRepository,transactionRepository,userRepository);
        try{
            return ResponseEntity.ok(transactionService.getAllTransactionByUser(user.get().getUserId(),pageable));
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
    /**
     * Endpoint that will trigger a deposit
     * */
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
     * Controller to retrieve all paged transactions viewed by the admin page
     * */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public ResponseEntity<Page<?>> showAllTransactionsAdminPaged(@RequestParam(defaultValue = "0") int page,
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
