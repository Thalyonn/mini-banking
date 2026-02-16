package com.htd.banking.TransactionsServices;

import com.htd.banking.model.Transaction;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
@Transactional
@SpringBootTest
public class ValidTransactionsServicesTest extends TransactionsTests {

    /**
     * Checks that upon successful transfers the transaction entries holds the correct and accurate information and account balances are modified
     * */
    @Test
    @Rollback(true)
    public void testFunctionalTransfers() throws Exception{

        String receiver  = account2.getAccountNumber();
        String sender = account1.getAccountNumber();
        BigDecimal amount = BigDecimal.valueOf(1);
        String description = "this is a test transfer";

        Transaction transaction=transactionService.transferFunds(sender,receiver,amount,description,mockUserDetails);

        assertEquals(sender, transaction.getSenderAccount().getAccountNumber());
        assertEquals(receiver,transaction.getReceiverAccount().getAccountNumber());
        assertEquals(amount,transaction.getAmount());
        assertEquals(description,transaction.getDescription());
        assertNotNull(transaction.getTimestamp());

        assertEquals(BigDecimal.valueOf(99),account1.getBalance());
        assertEquals(BigDecimal.valueOf(201),account2.getBalance());

        assertNotNull(transactionRepository.findByTransactionId(transaction.getTransactionId()));

    }
    /**
     * Checks that upon successful withdrawals the transaction entries holds the correct and accurate information and account balances are modified
     * */
    @Test
    @Rollback(true) //make it false when needed for debugging
    public void testFunctionalWithdraws() throws Exception{
        String account =account1.getAccountNumber();
        BigDecimal amount = BigDecimal.valueOf(10);
        String description = "this is a test withdraw";

        Transaction transaction=transactionService.withdraw(account,amount,description,mockUserDetails);
        assertEquals(account, transaction.getSenderAccount().getAccountNumber());
        assertNull(transaction.getReceiverAccount());
        assertEquals(amount,transaction.getAmount());
        assertEquals(description,transaction.getDescription());
        assertNotNull(transaction.getTimestamp());
        assertNotNull(transactionRepository.findByTransactionId(transaction.getTransactionId()));

        assertEquals(BigDecimal.valueOf(90),account1.getBalance());
    }
    /**
     * Checks that upon successful deposits the transaction entries holds the correct and accurate information and account balances are modified
     * */
    @Test
    @Rollback(true) //make it false when needed for debugging
    public void testFunctionalDeposit() throws Exception{
        String account =account1.getAccountNumber();
        BigDecimal amount = BigDecimal.valueOf(50);
        String description = "this is a deposit";

        Transaction transaction=transactionService.deposit(account,amount,description, mockUserDetails);
        assertEquals(account, transaction.getReceiverAccount().getAccountNumber());
        assertNull(transaction.getSenderAccount());
        assertEquals(amount,transaction.getAmount());
        assertEquals(description,transaction.getDescription());
        assertNotNull(transaction.getTimestamp());
        assertNotNull(transactionRepository.findByTransactionId(transaction.getTransactionId()));
        assertEquals(BigDecimal.valueOf(150),account1.getBalance());

    }

}
