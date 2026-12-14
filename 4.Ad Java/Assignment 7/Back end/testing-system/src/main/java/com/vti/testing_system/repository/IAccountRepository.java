package com.vti.testing_system.repository;

import com.vti.testing_system.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IAccountRepository extends JpaRepository<Account, Integer> {
    List<Account> findByUserNameContainsIgnoreCase(String userName);
    boolean existsByEmail(String email);
    boolean existsByUserName(String userName);
}
