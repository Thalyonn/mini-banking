package com.htd.banking.unit;

import com.htd.banking.exception.AccountAlreadyExistsException;
import com.htd.banking.exception.AccountNotFound;
import com.htd.banking.exception.UserNotFoundException;
import com.htd.banking.model.Account;
import com.htd.banking.model.User;
import com.htd.banking.repository.AccountRepository;
import com.htd.banking.repository.UserRepository;
import com.htd.banking.services.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AccountService accountService;

    private User testUser;
    private Account testAccount;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUserId(1L);
        testUser.setUsername("john wick");

        testAccount = new Account();
        testAccount.setAccountId(100L);
        testAccount.setUser(testUser);
        testAccount.setAccountNumber("ac-1-123");
        testAccount.setBalance(BigDecimal.valueOf(500));
    }

    // createAccount(User, String) 
    @Test
    void createAccount_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(accountRepository.findByAccountNumber("ac-1-123")).thenReturn(Optional.empty());
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

        Account result = accountService.createAccount(testUser, "ac-1-123");

        assertNotNull(result);
        assertEquals("ac-1-123", result.getAccountNumber());
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void createAccount_userNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> accountService.createAccount(testUser, "ac-1-123"));
    }

    @Test
    void createAccount_accountAlreadyExists() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(accountRepository.findByAccountNumber("ac-1-123")).thenReturn(Optional.of(testAccount));

        assertThrows(AccountAlreadyExistsException.class,
                () -> accountService.createAccount(testUser, "ac-1-123"));
    }

    // getBalance(String)
    @Test
    void getBalance_success() {
        when(accountRepository.findByAccountNumber("ac-1-123")).thenReturn(Optional.of(testAccount));

        BigDecimal balance = accountService.getBalance("ac-1-123");

        assertEquals(BigDecimal.valueOf(500), balance);
    }

    @Test
    void getBalance_accountNotFound() {
        when(accountRepository.findByAccountNumber("ac-1-123")).thenReturn(Optional.empty());

        assertThrows(AccountNotFound.class,
                () -> accountService.getBalance("ac-1-123"));
    }

    // updateBalance
    @Test
    void updateBalance_success() {
        when(accountRepository.findByAccountNumber("ac-1-123")).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

        Account updated = accountService.updateBalance("ac-1-123", BigDecimal.valueOf(1000));

        assertEquals(BigDecimal.valueOf(1000), updated.getBalance());
        verify(accountRepository).save(testAccount);
    }

    @Test
    void updateBalance_accountNotFound() {
        when(accountRepository.findByAccountNumber("ac-1-123")).thenReturn(Optional.empty());

        assertThrows(AccountNotFound.class,
                () -> accountService.updateBalance("ac-1-123", BigDecimal.valueOf(1000)));
    }

    // getAccountById
    @Test
    void getAccountById_success() {
        when(accountRepository.findById(100L)).thenReturn(Optional.of(testAccount));

        Account result = accountService.getAccountById(100L);

        assertEquals(100L, result.getAccountId());
    }

    @Test
    void getAccountById_notFound() {
        when(accountRepository.findById(100L)).thenReturn(Optional.empty());

        assertThrows(AccountNotFound.class,
                () -> accountService.getAccountById(100L));
    }

    // getAccountByNumber
    @Test
    void getAccountByNumber_success() {
        when(accountRepository.findByAccountNumber("ac-1-123")).thenReturn(Optional.of(testAccount));

        Account result = accountService.getAccountByNumber("ac-1-123");

        assertEquals("ac-1-123", result.getAccountNumber());
    }

    @Test
    void getAccountByNumber_notFound() {
        when(accountRepository.findByAccountNumber("ac-1-123")).thenReturn(Optional.empty());

        assertThrows(AccountNotFound.class,
                () -> accountService.getAccountByNumber("ac-1-123"));
    }
}

