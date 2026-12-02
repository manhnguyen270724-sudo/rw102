package backend.controller;

import backend.service.AccountService;
import backend.service.IAccountService;
import entity.Account;

public class AccountController {
    private final IAccountService accountService;

    public AccountController() {
        this.accountService = new AccountService();
    }

    public Account login(String email, String password) {
        return accountService.login(email, password);
    }
}
