package com.htd.banking.interfaces;

import com.htd.banking.dto.TransactionDto;
import com.htd.banking.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.util.List;

public interface TransactionService {
    Transaction transferFunds(String senderAccount, String receiverAccount, BigDecimal amount, String description, UserDetails userDetails);
    Page<TransactionDto> getTransactionsByAccount(String accountNumber, Pageable pageable);
    Page<TransactionDto> getAllTransactions(Pageable pageable); //for admins

}