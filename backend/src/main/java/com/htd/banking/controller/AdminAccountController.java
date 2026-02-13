package com.htd.banking.controller;

import com.htd.banking.dto.AccountResponse;
import com.htd.banking.model.Account;
import com.htd.banking.services.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/*
* TO DO: SET UP SECURITY CONFIG TO MAKE THESE ENDPOINTS
* ADMIN ONLY BESIDES THE PRE AUTHORIZE
*
*
* */
@RestController
@RequestMapping("/api/admin/accounts")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAccountController {

    private final AccountService accountService;

    @Autowired
    public AdminAccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        List<Account> accounts = accountService.getAllAccounts();
        return ResponseEntity.ok(
                accounts.stream().map(AccountResponse::new).toList()
        );
    }

    //get all accounts (paged)
    @GetMapping("/paged")
    public ResponseEntity<Page<AccountResponse>> getAllAccountsPaged(Pageable pageable) {
        Page<Account> accounts = accountService.getAllAccounts(pageable);
        Page<AccountResponse> responsePage = accounts.map(AccountResponse::new);
        return ResponseEntity.ok(responsePage);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AccountResponse>> getAccountsByUser(@PathVariable Long userId) {
        List<Account> accounts = accountService.getAccountsByUser(userId);
        return ResponseEntity.ok(
                accounts.stream().map(AccountResponse::new).toList()
        );
    }

    //get accounts by userId (paged)
    @GetMapping("/user/{userId}/paged")
    public ResponseEntity<Page<AccountResponse>> getAccountsByUserPaged(
            @PathVariable Long userId, Pageable pageable) {
        Page<Account> accounts = accountService.getAccountsByUser(userId, pageable);
        Page<AccountResponse> responsePage = accounts.map(AccountResponse::new);
        return ResponseEntity.ok(responsePage);
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponse> getAccountById(@PathVariable Long accountId) {
        Account account = accountService.getAccountById(accountId);
        return ResponseEntity.ok(new AccountResponse(account));
    }

    @GetMapping("/number/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccountByNumber(@PathVariable String accountNumber) {
        Account account = accountService.getAccountByNumber(accountNumber);
        return ResponseEntity.ok(new AccountResponse(account));
    }
}
