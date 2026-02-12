package com.htd.banking.interfaces;

import com.htd.banking.model.Account;
import com.htd.banking.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {
    Account createAccount(User user, String accountNumber); //for user
    BigDecimal getBalance(String accountNumber);
    Account updateBalance(String accountNumber, BigDecimal newBalance);
    List<Account> getAllAccounts(); //for admins
    Page<Account> getAllAccounts(Pageable pageable); //for admins
    List<Account> getAccountsByUser(Long userId); //for user and admin
    Page<Account> getAccountsByUser(Long userId, Pageable pageable); //for user and admin
    Account getAccountById(Long accountId); //direct lookup
    Account getAccountByNumber(String accountNumber); //alternative we can use
}

