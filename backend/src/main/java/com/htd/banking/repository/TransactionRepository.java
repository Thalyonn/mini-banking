package com.htd.banking.repository;

import com.htd.banking.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    @Query("SELECT t FROM Transaction t " +
            "LEFT JOIN t.senderAccount s " + // Explicitly Left Join Sender
            "LEFT JOIN t.receiverAccount r " + // Explicitly Left Join Receiver
            "WHERE s.accountNumber = :accountNumber " +
            "OR r.accountNumber = :accountNumber "+
            " ORDER BY t.timestamp DESC")
    List<Transaction> findByAccountNumber(@Param("accountNumber")String accountNumber);
    @Query("SELECT t FROM Transaction t " +
            "LEFT JOIN t.senderAccount s " + // Explicitly Left Join Sender
            "LEFT JOIN t.receiverAccount r " + // Explicitly Left Join Receiver
            "WHERE s.accountNumber = :accountNumber " +
            "OR r.accountNumber = :accountNumber" +
            " ORDER BY t.timestamp DESC")
    Page<Transaction> findByAccountNumber(@Param("accountNumber")String accountNumber, Pageable pageable);

    Transaction findByTransactionId(Long id);

    @Query("SELECT t FROM Transaction t ORDER BY timestamp DESC")
    Page<Transaction > findAll(Pageable pageable);

    @Query("SELECT DISTINCT t FROM Transaction t " +
            "LEFT JOIN t.senderAccount s " + // Explicitly Left Join Sender
            "LEFT JOIN t.receiverAccount r " +
            "WHERE t.senderAccount.user.id = :userId " +
            "OR t.receiverAccount.user.id = :userId " +
            "ORDER BY t.timestamp DESC")
    List<Transaction> findAllByUserId(@Param("userId") Long userId);

    @Query("SELECT DISTINCT t FROM Transaction t " +
            "LEFT JOIN t.senderAccount s " + // Explicitly Left Join Sender
            "LEFT JOIN t.receiverAccount r " +
            "WHERE t.senderAccount.user.id = :userId " +
            "OR t.receiverAccount.user.id = :userId " +
            "ORDER BY t.timestamp DESC")
    Page<Transaction> findAllByUserId(@Param("userId") Long userId,Pageable pageable);
}
