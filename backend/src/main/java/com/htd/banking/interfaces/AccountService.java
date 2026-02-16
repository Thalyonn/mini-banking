package com.htd.banking.interfaces;

import com.htd.banking.model.Account;
import com.htd.banking.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

/**
 * The interface Account service.
 */
public interface AccountService {
    /**
     * Create account.
     *
     * @param user          the user
     * @param accountNumber the account number
     * @return the account
     */
    Account createAccount(User user, String accountNumber); //for user

    /**
     * Gets balance.
     *
     * @param accountNumber the account number
     * @return the balance
     */
    BigDecimal getBalance(String accountNumber);

    /**
     * Update balance account.
     *
     * @param accountNumber the account number
     * @param newBalance    the new balance
     * @return the account
     */
    Account updateBalance(String accountNumber, BigDecimal newBalance);

    /**
     * Gets all accounts.
     *
     * @return the all accounts
     */
    List<Account> getAllAccounts(); //for admins

    /**
     * Gets all accounts.
     *
     * @param pageable the pageable
     * @return the all accounts
     */
    Page<Account> getAllAccounts(Pageable pageable); //for admins

    /**
     * Gets accounts by user.
     *
     * @param userId the user id
     * @return the accounts by user
     */
    List<Account> getAccountsByUser(Long userId); //for user and admin

    /**
     * Gets accounts by user.
     *
     * @param userId   the user id
     * @param pageable the pageable
     * @return the accounts by user
     */
    Page<Account> getAccountsByUser(Long userId, Pageable pageable); //for user and admin

    /**
     * Gets account by id.
     *
     * @param accountId the account id
     * @return the account by id
     */
    Account getAccountById(Long accountId); //direct lookup

    /**
     * Gets account by number.
     *
     * @param accountNumber the account number
     * @return the account by number
     */
    Account getAccountByNumber(String accountNumber); //alternative we can use
}

