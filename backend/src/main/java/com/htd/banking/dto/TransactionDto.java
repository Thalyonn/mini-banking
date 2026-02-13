package com.htd.banking.dto;

import com.htd.banking.model.Account;
import com.htd.banking.model.Transaction;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class TransactionDto {

    private LocalDateTime timestamp;
    private String senderAccount;
    private String receiverAccount;
    private BigDecimal amount;
    private String description;
    private Long transactionId;

    public TransactionDto(Transaction transaction){
        this.timestamp=transaction.getTimestamp();
        this.senderAccount = transaction.getSenderAccount().getAccountNumber();
        this.receiverAccount = transaction.getReceiverAccount().getAccountNumber();
        this.amount = transaction.getAmount();
        this.transactionId = transaction.getTransactionId();
        this.description = transaction.getDescription();

    }
}
