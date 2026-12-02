package backend.service;

import entity.Account;

public interface IAccountService {
    Account login(String email, String password);
}
