package com.htd.banking.TransactionsServices;

import com.htd.banking.model.Account;
import com.htd.banking.model.User;
import com.htd.banking.repository.AccountRepository;
import com.htd.banking.repository.TransactionRepository;
import com.htd.banking.repository.UserRepository;
import com.htd.banking.services.AccountService;
import com.htd.banking.services.TransactionService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
/**
 * Superclass mostly holding the shared attributes between valid and invalid tests
 * */
public class TransactionsTests {
    @Autowired
    protected UserRepository userRepository;
    @Autowired
    protected AccountRepository accountRepository;
    @Autowired
    protected TransactionRepository transactionRepository;
    @Autowired
    protected TransactionService transactionService;

    @Autowired
    protected AccountService accountService;
    protected Account account1;
    protected Account account2;
    protected User testUser;
    @Autowired
    protected EntityManager entityManager;
    protected UserDetails mockUserDetails;
    /**
     * Method to setup existing accounts and users before each test to simulate the database conditions for all the tests
     * */
    @BeforeEach
    public void setup(){
        testUser = new User();
        testUser.setUsername("arando");
        testUser.setPassword("password");
        testUser.setRole("Test");
        userRepository.save(testUser);

        account1 = new Account();
        account1.setBalance(BigDecimal.valueOf(100));
        account1.setUser(testUser);
        account1.setAccountNumber("acc-100");

        account2 = new Account();
        account2.setBalance(BigDecimal.valueOf(200));
        account2.setUser(testUser);
        account2.setAccountNumber("acc-101");

        accountRepository.save(account1);
        accountRepository.save(account2);
        accountRepository.flush();

        mockUserDetails = org.springframework.security.core.userdetails.User
                .withUsername("arando")
                .password("password") // doesn't really matter
                .authorities("ROLE_USER")
                .build();
    }
}
