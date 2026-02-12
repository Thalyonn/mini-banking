package com.htd.banking.repository;

import com.htd.banking.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    @Query("SELECT t FROM Transaction t WHERE " +
            " (t.senderAccount) =  :accountNumber OR (t.receiverAccount) = :accountNumber")
    List<Transaction> findByAccountNumber(String accountNumber);
    @Query("SELECT t FROM Transaction t WHERE " +
            " (t.senderAccount) =  :accountNumber OR (t.receiverAccount) = :accountNumber")
    Page<Transaction> findByAccountNumber(String accountNumber, Pageable pageable);

    Transaction findByTransactionId(Long id);

}
