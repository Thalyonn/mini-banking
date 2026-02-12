package com.htd.banking.TransactionsServices;

import com.htd.banking.model.Transaction;
import com.htd.banking.repository.AccountRepository;
import com.htd.banking.repository.TransactionRepository;
import com.htd.banking.repository.UserRepository;
import com.htd.banking.services.AccountService;
import com.htd.banking.services.TransactionService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
@Transactional
@SpringBootTest
public class ValidTransactionsServicesTest {
    @Autowired
    UserRepository userRepository;
    @Autowired
    AccountRepository accountRepository;
    @Autowired
    TransactionRepository transactionRepository;
    @Autowired
    TransactionService transactionService;

    @Autowired
    AccountService accountService;

    //these values were based on my tables i hard coded into sql as such it may fail for you guys for now
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testFunctionalTransfers() throws Exception{
        String receiver  ="100";
        String sender ="101";
        BigDecimal amount = BigDecimal.valueOf(1);
        String description = "this is a test transfer";

        Transaction transaction=transactionService.transferFunds(sender,receiver,amount,description);
        assertEquals(sender, transaction.getSenderAccount().getAccountNumber());
        assertEquals(receiver,transaction.getReceiverAccount().getAccountNumber());
        assertEquals(amount,transaction.getAmount());
        assertEquals(description,transaction.getDescription());
        assertNotNull(transaction.getTimestamp());
        assertNotNull(transactionRepository.findByTransactionId(transaction.getTransactionId()));

    }

    @Test
    @Rollback(true) //make it false when needed for debugging
    public void testFunctionalWithdraws() throws Exception{
        String account ="100";
        BigDecimal amount = BigDecimal.valueOf(1);
        String description = "this is a test withdraw";

        Transaction transaction=transactionService.withdraw(account,amount,description);
        assertEquals(account, transaction.getSenderAccount().getAccountNumber());
        assertNull(transaction.getReceiverAccount());
        assertEquals(amount,transaction.getAmount());
        assertEquals(description,transaction.getDescription());
        assertNotNull(transaction.getTimestamp());
        assertNotNull(transactionRepository.findByTransactionId(transaction.getTransactionId()));

    }
    @Test
    @Rollback(true) //make it false when needed for debugging
    public void testFunctionalDeposit() throws Exception{
        String account ="100";
        BigDecimal amount = BigDecimal.valueOf(1);
        String description = "this is a deposit";

        Transaction transaction=transactionService.deposit(account,amount,description);
        assertEquals(account, transaction.getReceiverAccount().getAccountNumber());
        assertNull(transaction.getSenderAccount());
        assertEquals(amount,transaction.getAmount());
        assertEquals(description,transaction.getDescription());
        assertNotNull(transaction.getTimestamp());
        assertNotNull(transactionRepository.findByTransactionId(transaction.getTransactionId()));

    }

}
