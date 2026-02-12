package com.htd.banking.controller;

import com.htd.banking.dto.AccountRequest;
import com.htd.banking.dto.AccountResponse;
import com.htd.banking.dto.BalanceResponse;
import com.htd.banking.dto.TransactionRequest;
import com.htd.banking.model.Account;
import com.htd.banking.model.User;
import com.htd.banking.services.AccountService;
import com.htd.banking.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService accountService;
    private final UserService userService;
    public AccountController(AccountService accountService, UserService userService) {
        this.accountService = accountService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody AccountRequest request) {
        User user = new User();
        user.setUserId(request.getUserId());
        Account account = accountService.createAccount(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(new AccountResponse(account));
    }

    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<BalanceResponse> getBalance(
            @PathVariable String accountNumber,
            @AuthenticationPrincipal UserDetails userDetails) {
        BigDecimal balance = accountService.getBalance(accountNumber, userDetails);
        return ResponseEntity.ok(new BalanceResponse(accountNumber, balance));
    }

    @PostMapping("/{accountNumber}/deposit")
    public ResponseEntity<AccountResponse> deposit(
            @PathVariable String accountNumber,
            @Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Account updated = accountService.deposit(accountNumber, request.getAmount(), userDetails);
        return ResponseEntity.ok(new AccountResponse(updated));
    }

    @PostMapping("/{accountNumber}/withdraw")
    public ResponseEntity<AccountResponse> withdraw(
            @PathVariable String accountNumber,
            @Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Account updated = accountService.withdraw(accountNumber, request.getAmount(), userDetails);
        return ResponseEntity.ok(new AccountResponse(updated));
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getMyAccounts(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        Optional<User> user = userService.getUserByUsername(userDetails.getUsername());
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        List<Account> accounts = accountService.getAccountsByUser(user.get().getUserId());
        return ResponseEntity.ok(
                accounts.stream().map(AccountResponse::new).toList()
        );
    }


}
