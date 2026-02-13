package com.htd.banking.TransactionsServices;

import com.htd.banking.exception.AccountNotFound;
import com.htd.banking.exception.InsufficientBalanceException;
import com.htd.banking.exception.NegativeAmountException;
import com.htd.banking.model.Transaction;
import com.htd.banking.repository.TransactionRepository;
import com.htd.banking.services.AccountService;
import com.htd.banking.services.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import jakarta.transaction.Transactional;
import org.springframework.test.annotation.Rollback;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Transactional
@SpringBootTest
public class InvalidTransactionsTests {

    @Autowired
    TransactionRepository transactionRepository;
    @Autowired
    TransactionService transactionService;

    @Autowired
    AccountService accountService;

    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testNonExistentTransferReceiver() throws Exception{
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
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testNonExistentTransferSender() throws Exception {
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
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testInsufficientTransferBalance() throws Exception{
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
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testNegativeTransferAmount() throws Exception{
        String receiver  ="100";
        String sender ="101";
        BigDecimal amount = BigDecimal.valueOf(-900);
        String description = "this is a test";

        Exception exception = assertThrows(NegativeAmountException.class, () -> {
            Transaction transaction = transactionService.transferFunds(sender, receiver, amount, description);

        });
        assertEquals("Amount cannot be Greater than or Equal to zero", exception.getMessage());

    }
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testZeroTransferAmount() throws Exception{
        String receiver  ="100";
        String sender ="101";
        BigDecimal amount = BigDecimal.valueOf(0);
        String description = "this is a test";

        Exception exception = assertThrows(NegativeAmountException.class, () -> {
            Transaction transaction = transactionService.transferFunds(sender, receiver, amount, description);

        });
        assertEquals("Amount cannot be Greater than or Equal to zero", exception.getMessage());

    }
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testNullReceiverTransfer() throws Exception{
        String receiver  =null;
        String sender ="101";
        BigDecimal amount = BigDecimal.valueOf(1);
        String description = "this is a test";

        Exception exception = assertThrows(AccountNotFound.class, () -> {
            Transaction transaction = transactionService.transferFunds(sender, receiver, amount, description);
        });
        assertEquals("Account not found", exception.getMessage());

    }

    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testNonExistentAccountWithdraw() throws Exception{
        String account ="non-account";
        BigDecimal amount = BigDecimal.valueOf(1);
        String description = "this is a test";

        Exception exception = assertThrows(AccountNotFound.class, () -> {
            Transaction transaction=transactionService.withdraw(account,amount,description);

        });
        assertEquals("Account not found", exception.getMessage());

    }
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testNegativeAmountWithdraw() throws Exception{
        String account ="100";
        BigDecimal amount = BigDecimal.valueOf(-10);
        String description = "";

        Exception exception = assertThrows(NegativeAmountException.class, () -> {
            Transaction transaction=transactionService.withdraw(account,amount,description);

        });
        assertEquals("Amount cannot be Greater than or Equal to zero", exception.getMessage());

    }
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testZeroAmountWithdraw() throws Exception{
        String account ="101";
        BigDecimal amount = BigDecimal.valueOf(0);
        String description = "";

        Exception exception = assertThrows(NegativeAmountException.class, () -> {
            Transaction transaction=transactionService.withdraw(account,amount,description);

        });
        assertEquals("Amount cannot be Greater than or Equal to zero", exception.getMessage());
    }

    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testInsufficientAmountWithdraw() throws Exception{
        String account ="101";
        BigDecimal amount = BigDecimal.valueOf(999999999);
        String description = "";

        Exception exception = assertThrows(InsufficientBalanceException.class, () -> {
            Transaction transaction=transactionService.withdraw(account,amount,description);

        });
        assertEquals("Insufficient balance to withdraw", exception.getMessage());
    }

    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testNonExistentAccountDeposit() throws Exception{
        String account ="non-account";
        BigDecimal amount = BigDecimal.valueOf(1);
        String description = "this is a test";

        Exception exception = assertThrows(AccountNotFound.class, () -> {
            Transaction transaction=transactionService.deposit(account,amount,description);

        });
        assertEquals("Account not found", exception.getMessage());

    }
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testNegativeAmountDeposit() throws Exception{
        String account ="100";
        BigDecimal amount = BigDecimal.valueOf(-10);
        String description = "";

        Exception exception = assertThrows(NegativeAmountException.class, () -> {
            Transaction transaction=transactionService.deposit(account,amount,description);

        });
        assertEquals("Amount cannot be Greater than or Equal to zero", exception.getMessage());

    }
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testZeroAmountDeposit() throws Exception{
        String account ="101";
        BigDecimal amount = BigDecimal.valueOf(0);
        String description = "";

        Exception exception = assertThrows(NegativeAmountException.class, () -> {
            Transaction transaction=transactionService.deposit(account,amount,description);

        });
        assertEquals("Amount cannot be Greater than or Equal to zero", exception.getMessage());
    }

}
