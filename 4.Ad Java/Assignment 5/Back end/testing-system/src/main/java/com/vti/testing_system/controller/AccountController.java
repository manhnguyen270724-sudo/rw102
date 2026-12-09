package com.vti.testing_system.controller;

import com.vti.testing_system.dto.AccountRequest;
import com.vti.testing_system.entity.Account;
import com.vti.testing_system.service.IAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin("*")
public class AccountController {

    @Autowired
    private IAccountService accountService;

    @GetMapping("api/v1/accounts")
    public List<Account> findAll() {
        return accountService.findAll();
    }

    @GetMapping("api/v1/accounts/{id}")
    public Account findById(@PathVariable Integer id) {
        return accountService.findById(id);
    }

    @GetMapping("api/v1/accounts/search")
    public List<Account> findByUserName(@RequestParam(name = "userName") String userName) {
        return accountService.findByUserName(userName);
    }

    @PostMapping("api/v1/accounts")
    public Account create(@RequestBody AccountRequest request) {
        return accountService.create(request);
    }

    @PutMapping("api/v1/accounts/{id}")
    public Account update(@PathVariable Integer id, @RequestBody AccountRequest request) {
        return accountService.update(id, request);
    }

    @DeleteMapping("api/v1/accounts/{id}")
    public void deleteById(@PathVariable Integer id) {
        accountService.deleteById(id);
    }
}
