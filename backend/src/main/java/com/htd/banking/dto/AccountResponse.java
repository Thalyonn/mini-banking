package com.htd.banking.dto;

import com.htd.banking.model.Account;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountResponse {
    private Long accountId;
    private String accountNumber;
    private BigDecimal balance;
    private Long userId;

    public AccountResponse(Account account) {
        this.accountId = account.getAccountId();
        this.accountNumber = account.getAccountNumber();
        this.balance = account.getBalance();
        this.userId = account.getUser().getUserId();
    }
}