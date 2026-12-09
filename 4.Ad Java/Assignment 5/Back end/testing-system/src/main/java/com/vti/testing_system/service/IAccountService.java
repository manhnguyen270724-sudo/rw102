package com.vti.testing_system.service;

import com.vti.testing_system.dto.AccountRequest;
import com.vti.testing_system.entity.Account;

import java.util.List;

public interface IAccountService {
    List<Account> findAll();
    Account findById(Integer id);
    List<Account> findByUserName(String userName);
    Account create(AccountRequest request);
    Account update(Integer id, AccountRequest request);
    void deleteById(Integer id);
}
