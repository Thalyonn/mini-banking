package com.htd.banking.repository;


import com.htd.banking.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByAccountNumber(String accountNumber);
    //Account findByAccountNumber(String accountNumber);
}
