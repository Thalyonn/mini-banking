package com.htd.banking;

import com.htd.banking.exception.AccountNotFound;
import com.htd.banking.exception.InsufficientBalanceException;
import com.htd.banking.exception.NegativeAmountException;
import com.htd.banking.model.Transaction;
import com.htd.banking.repository.AccountRepository;
import com.htd.banking.repository.TransactionRepository;
import com.htd.banking.repository.UserRepository;
import com.htd.banking.services.AccountService;
import com.htd.banking.services.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class TransactionsServicesTest {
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
    public void testFunctionalTransaction() throws Exception{
        String receiver  ="100";
        String sender ="101";
        BigDecimal amount = BigDecimal.valueOf(1);
        String description = "this is a test";

        Transaction transaction=transactionService.transferFunds(sender,receiver,amount,description);
        assertEquals(sender, transaction.getSenderAccount().getAccountNumber());
        assertEquals(receiver,transaction.getReceiverAccount().getAccountNumber());
        assertEquals(amount,transaction.getAmount());
        assertEquals(description,transaction.getDescription());
        assertNotNull(transaction.getTimestamp());
        assertNotNull(transactionRepository.findByTransactionId(transaction.getTransactionId()));

    }
    @Test
    public void testNonExistentReceiver() throws Exception{
        String receiver  ="999999999";
        String sender ="101";
        BigDecimal amount = BigDecimal.valueOf(1);
        String description = "this is a test";
        Exception exception = assertThrows(AccountNotFound.class, () -> {
            Transaction transaction = transactionService.transferFunds(sender,receiver, amount,description);

        });
        assertEquals("Account not found",exception.getMessage());


    }
    @Test
    public void testNonExistentSender() throws Exception {
        String receiver = "100";
        String sender = "999999999999999";
        BigDecimal amount = BigDecimal.valueOf(1);
        String description = "this is a test";
        Exception exception = assertThrows(AccountNotFound.class, () -> {
            Transaction transaction = transactionService.transferFunds(sender, receiver, amount, description);

        });
        assertEquals("Account not found", exception.getMessage());

    }
    @Test
    public void testInsufficientBalance() throws Exception{
        String receiver  ="100";
        String sender ="101";
        BigDecimal amount = BigDecimal.valueOf(9999999);
        String description = "this is a test";

        Exception exception = assertThrows(InsufficientBalanceException.class, () -> {
            Transaction transaction = transactionService.transferFunds(sender, receiver, amount, description);

        });
        assertEquals("Sender has insufficient balance", exception.getMessage());

    }
    @Test
    public void testNegativeAmount() throws Exception{
        String receiver  ="100";
        String sender ="101";
        BigDecimal amount = BigDecimal.valueOf(-900);
        String description = "this is a test";

        Exception exception = assertThrows(NegativeAmountException.class, () -> {
            Transaction transaction = transactionService.transferFunds(sender, receiver, amount, description);

        });
        assertEquals("Amount cannot be a negative number", exception.getMessage());

    }
}
