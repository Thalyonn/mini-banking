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

/**
 * The type Admin account controller.
 */
@RestController
@RequestMapping("/api/admin/accounts")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAccountController {

    private final AccountService accountService;

    /**
     * Instantiates a new Admin account controller.
     *
     * @param accountService the account service
     */
    public AdminAccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * Gets all accounts.
     *
     * @return the all accounts
     */
    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        List<Account> accounts = accountService.getAllAccounts();
        return ResponseEntity.ok(
                accounts.stream().map(AccountResponse::new).toList()
        );
    }

    /**
     * Gets all accounts paged.
     *
     * @param pageable the pageable
     * @return the all accounts paged
     */
//get all accounts (paged)
    @GetMapping("/paged")
    public ResponseEntity<Page<AccountResponse>> getAllAccountsPaged(Pageable pageable) {
        Page<Account> accounts = accountService.getAllAccounts(pageable);
        Page<AccountResponse> responsePage = accounts.map(AccountResponse::new);
        return ResponseEntity.ok(responsePage);
    }

    /**
     * Gets accounts by user.
     *
     * @param userId the user id
     * @return the accounts by user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AccountResponse>> getAccountsByUser(@PathVariable Long userId) {
        List<Account> accounts = accountService.getAccountsByUser(userId);
        return ResponseEntity.ok(
                accounts.stream().map(AccountResponse::new).toList()
        );
    }

    /**
     * Gets accounts by user paged.
     *
     * @param userId   the user id
     * @param pageable the pageable
     * @return the accounts by user paged
     */
//get accounts by userId (paged)
    @GetMapping("/user/{userId}/paged")
    public ResponseEntity<Page<AccountResponse>> getAccountsByUserPaged(
            @PathVariable Long userId, Pageable pageable) {
        Page<Account> accounts = accountService.getAccountsByUser(userId, pageable);
        Page<AccountResponse> responsePage = accounts.map(AccountResponse::new);
        return ResponseEntity.ok(responsePage);
    }

    /**
     * Gets account by id.
     *
     * @param accountId the account id
     * @return the account by id
     */
    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponse> getAccountById(@PathVariable Long accountId) {
        Account account = accountService.getAccountById(accountId);
        return ResponseEntity.ok(new AccountResponse(account));
    }

    /**
     * Gets account by number.
     *
     * @param accountNumber the account number
     * @return the account by number
     */
    @GetMapping("/number/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccountByNumber(@PathVariable String accountNumber) {
        Account account = accountService.getAccountByNumber(accountNumber);
        return ResponseEntity.ok(new AccountResponse(account));
    }
}
