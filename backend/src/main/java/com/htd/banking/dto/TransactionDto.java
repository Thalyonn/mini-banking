package com.htd.banking.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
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
/**
 * Holds the transaction information that will be displayed
 * */
public class TransactionDto {

    private LocalDateTime timestamp;
    private String senderAccount;
    @JsonProperty("receiverAccount")
    private String receiverAccount;
    private BigDecimal amount;
    private String description;
    private Long transactionId;

    public TransactionDto(Transaction transaction){
        this.timestamp=transaction.getTimestamp();
        if(transaction.getSenderAccount()!=null)
            this.senderAccount = transaction.getSenderAccount().getAccountNumber();
        else senderAccount="Deposit";
        if(transaction.getReceiverAccount()!=null)
            this.receiverAccount = transaction.getReceiverAccount().getAccountNumber();
        else
            this.receiverAccount ="Withdrawal";
        this.amount = transaction.getAmount();
        this.transactionId = transaction.getTransactionId();
        this.description = transaction.getDescription();

    }
}
