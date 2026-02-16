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

/**
 * The type Account controller.
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService accountService;
    private final UserService userService;

    /**
     * Instantiates a new Account controller.
     *
     * @param accountService the account service
     * @param userService    the user service
     */
    public AccountController(AccountService accountService, UserService userService) {
        this.accountService = accountService;
        this.userService = userService;
    }

    /**
     * Create account response entity.
     *
     * @param userDetails the user details
     * @return the response entity
     */
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            System.out.println("No authenticated user found!");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build(); }
        Optional<User> user = userService.getUserByUsername(userDetails.getUsername());
        if(user.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        Account account = accountService.createAccount(user.get());
        return ResponseEntity.status(HttpStatus.CREATED).body(new AccountResponse(account));
    }

    /**
     * Gets balance.
     *
     * @param accountNumber the account number
     * @param userDetails   the user details
     * @return the balance
     */
    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<BalanceResponse> getBalance(
            @PathVariable String accountNumber,
            @AuthenticationPrincipal UserDetails userDetails) {
        BigDecimal balance = accountService.getBalance(accountNumber, userDetails);
        return ResponseEntity.ok(new BalanceResponse(accountNumber, balance));
    }

    /**
     * Gets my accounts.
     *
     * @param userDetails the user details
     * @return the my accounts
     */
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
