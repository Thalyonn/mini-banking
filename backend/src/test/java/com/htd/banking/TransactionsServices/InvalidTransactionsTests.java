package com.htd.banking.TransactionsServices;

import com.htd.banking.exception.AccountNotFound;
import com.htd.banking.exception.InsufficientBalanceException;
import com.htd.banking.exception.InvalidSenderReceiverException;
import com.htd.banking.exception.NegativeAmountException;
import com.htd.banking.model.Transaction;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import jakarta.transaction.Transactional;
import org.springframework.test.annotation.Rollback;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Transactional
@SpringBootTest
public class InvalidTransactionsTests extends TransactionsTests {

    /**
     * Checks that the correct exception and message is thrown when the sender and receiver is the same account
     * */
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testSameSenderAndReceiver() throws Exception{
        String receiver  =account1.getAccountNumber();
        String sender =account1.getAccountNumber();
        BigDecimal amount = BigDecimal.valueOf(1);
        String description = "this is a test";
        Exception exception = assertThrows(InvalidSenderReceiverException.class, () -> {
            Transaction transaction = transactionService.transferFunds(sender,receiver, amount,description,mockUserDetails);

        });
        assertEquals("Sender and Receiver account cannot be the same!",exception.getMessage());
        assertEquals(BigDecimal.valueOf(100),account1.getBalance());

    }
    /**
     * Checks that the correct exception and message is thrown when the receiver does not exist
     * */
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testNonExistentTransferReceiver() throws Exception{
        String receiver  ="999999999";
        String sender =account1.getAccountNumber();
        BigDecimal amount = BigDecimal.valueOf(1);
        String description = "this is a test";
        Exception exception = assertThrows(AccountNotFound.class, () -> {
            Transaction transaction = transactionService.transferFunds(sender,receiver, amount,description,mockUserDetails);

        });
        assertEquals("Account not found",exception.getMessage());
        assertEquals(BigDecimal.valueOf(100),account1.getBalance());

    }
    /**
     * Checks that the correct exception and message is thrown when the sender does not exist
     * */
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testNonExistentTransferSender() throws Exception {
        String receiver = account2.getAccountNumber();
        String sender = "999999999999999";
        BigDecimal amount = BigDecimal.valueOf(1);
        String description = "this is a test";
        Exception exception = assertThrows(AccountNotFound.class, () -> {
            Transaction transaction = transactionService.transferFunds(sender, receiver, amount, description,mockUserDetails);

        });
        assertEquals("Account not found", exception.getMessage());
        assertEquals(BigDecimal.valueOf(200),account2.getBalance());

    }
    /**
     * Checks that the correct exception and message is thrown when the sender sends money higher than their balance
     * */
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testInsufficientTransferBalance() throws Exception{
        String receiver  =account1.getAccountNumber();
        String sender =account2.getAccountNumber();
        BigDecimal amount = BigDecimal.valueOf(9999999);
        String description = "this is a test";

        Exception exception = assertThrows(InsufficientBalanceException.class, () -> {
            Transaction transaction = transactionService.transferFunds(sender, receiver, amount, description,mockUserDetails);

        });
        assertEquals("Sender has insufficient balance", exception.getMessage());
        assertEquals(BigDecimal.valueOf(200),account2.getBalance());
        assertEquals(BigDecimal.valueOf(100),account1.getBalance());

    }
    /**
     * Checks that the correct exception and message is thrown when the sender sends negative money
     * */
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testNegativeTransferAmount() throws Exception{
        String receiver  =account2.getAccountNumber();
        String sender =account1.getAccountNumber();
        BigDecimal amount = BigDecimal.valueOf(-900);
        String description = "this is a test";

        Exception exception = assertThrows(NegativeAmountException.class, () -> {
            Transaction transaction = transactionService.transferFunds(sender, receiver, amount, description,mockUserDetails);

        });
        assertEquals("Amount cannot be Greater than or Equal to zero", exception.getMessage());
        assertEquals(BigDecimal.valueOf(200),account2.getBalance());
        assertEquals(BigDecimal.valueOf(100),account1.getBalance());
    }
    /**
     * Checks that the correct exception and message is thrown when the sender sends 0 money
     * */
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testZeroTransferAmount() throws Exception{
        String receiver  =account2.getAccountNumber();
        String sender =account1.getAccountNumber();
        BigDecimal amount = BigDecimal.valueOf(0);
        String description = "this is a test";

        Exception exception = assertThrows(NegativeAmountException.class, () -> {
            Transaction transaction = transactionService.transferFunds(sender, receiver, amount, description,mockUserDetails);

        });
        assertEquals("Amount cannot be Greater than or Equal to zero", exception.getMessage());
        assertEquals(BigDecimal.valueOf(200),account2.getBalance());
        assertEquals(BigDecimal.valueOf(100),account1.getBalance());
    }
    /**
     * Checks that the correct exception and message is thrown when the sender sends negative money
     * */
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testNullReceiverTransfer() throws Exception{
        String receiver  =null;
        String sender =account2.getAccountNumber();
        BigDecimal amount = BigDecimal.valueOf(1);
        String description = "this is a test";

        Exception exception = assertThrows(AccountNotFound.class, () -> {
            Transaction transaction = transactionService.transferFunds(sender, receiver, amount, description, mockUserDetails);
        });
        assertEquals("Account not found", exception.getMessage());
        assertEquals(BigDecimal.valueOf(200),account2.getBalance());
    }
    /**
     * Checks that the correct exception and message is thrown when the account trying to withdraw does not exist
     * */
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testNonExistentAccountWithdraw() throws Exception{
        String account ="non-account";
        BigDecimal amount = BigDecimal.valueOf(1);
        String description = "this is a test";

        Exception exception = assertThrows(AccountNotFound.class, () -> {
            Transaction transaction=transactionService.withdraw(account,amount,description, mockUserDetails);

        });
        assertEquals("Account not found", exception.getMessage());

    }
    /**
     * Checks that the correct exception and message is thrown when withdraw amount is negative
     * */
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testNegativeAmountWithdraw() throws Exception{
        String account = account1.getAccountNumber();
        BigDecimal amount = BigDecimal.valueOf(-10);
        String description = "";

        Exception exception = assertThrows(NegativeAmountException.class, () -> {
            Transaction transaction=transactionService.withdraw(account,amount,description,mockUserDetails);

        });
        assertEquals("Amount cannot be Greater than or Equal to zero", exception.getMessage());
        assertEquals(BigDecimal.valueOf(100),account1.getBalance());
    }
    /**
     * Checks that the correct exception and message is thrown when withdraw amount is 0
     * */
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testZeroAmountWithdraw() throws Exception{
        String account =account1.getAccountNumber();
        BigDecimal amount = BigDecimal.valueOf(0);
        String description = "";

        Exception exception = assertThrows(NegativeAmountException.class, () -> {
            Transaction transaction=transactionService.withdraw(account,amount,description,mockUserDetails);

        });
        assertEquals("Amount cannot be Greater than or Equal to zero", exception.getMessage());
        assertEquals(BigDecimal.valueOf(100),account1.getBalance());
    }
    /**
     * Checks that the correct exception and message is thrown when withdraw more than the account balance
     * */
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testInsufficientAmountWithdraw() throws Exception{
        String account =account1.getAccountNumber();
        BigDecimal amount = BigDecimal.valueOf(999999999);
        String description = "";

        Exception exception = assertThrows(InsufficientBalanceException.class, () -> {
            Transaction transaction=transactionService.withdraw(account,amount,description,mockUserDetails);

        });
        assertEquals("Insufficient balance to withdraw", exception.getMessage());
        assertEquals(BigDecimal.valueOf(100),account1.getBalance());
    }
    /**
     * Checks that the correct exception and message is thrown when account trying to deposit does not exist
     * */
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testNonExistentAccountDeposit() throws Exception{
        String account ="non-account";
        BigDecimal amount = BigDecimal.valueOf(1);
        String description = "this is a test";

        Exception exception = assertThrows(AccountNotFound.class, () -> {
            Transaction transaction=transactionService.deposit(account,amount,description,mockUserDetails);

        });
        assertEquals("Account not found", exception.getMessage());

    }
    /**
     * Checks that the correct exception and message is thrown when depositing negative amounts
     * */
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testNegativeAmountDeposit() throws Exception{
        String account =account1.getAccountNumber();
        BigDecimal amount = BigDecimal.valueOf(-10);
        String description = "";

        Exception exception = assertThrows(NegativeAmountException.class, () -> {
            Transaction transaction=transactionService.deposit(account,amount,description,mockUserDetails);

        });
        assertEquals("Amount cannot be Greater than or Equal to zero", exception.getMessage());
        assertEquals(BigDecimal.valueOf(100),account1.getBalance());

    }
    /**
     * Checks that the correct exception and message is thrown when depositing 0
     * */
    @Test
    @Rollback(true) //make it false when needed to see what happens in db for debugging
    public void testZeroAmountDeposit() throws Exception{
        String account =account1.getAccountNumber();
        BigDecimal amount = BigDecimal.valueOf(0);
        String description = "";

        Exception exception = assertThrows(NegativeAmountException.class, () -> {
            Transaction transaction=transactionService.deposit(account,amount,description, mockUserDetails);

        });
        assertEquals("Amount cannot be Greater than or Equal to zero", exception.getMessage());
        assertEquals(BigDecimal.valueOf(100),account1.getBalance());
    }

}
