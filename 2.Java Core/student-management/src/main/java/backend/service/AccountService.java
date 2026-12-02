package backend.service;

import backend.repository.AccountRepository;
import backend.repository.IAccountRepository;
import entity.Account;
import exception.ValidationException;

public class AccountService implements IAccountService {
    private final IAccountRepository accountRepository;

    public AccountService() {
        this.accountRepository = new AccountRepository();
    }

    @Override
    public Account login(String email, String password) {
        if (email == null || email.isBlank()) {
            throw new ValidationException("Email không được để trống.");
        }
        if (password == null || password.isBlank()) {
            throw new ValidationException("Mật khẩu không được để trống.");
        }

        Account account = accountRepository.findByEmail(email.trim());
        if (account == null) {
            throw new ValidationException("Email không tồn tại trong hệ thống.");
        }

        if (!password.equals(account.getPassword())) {
            throw new ValidationException("Mật khẩu không đúng.");
        }

        return account;
    }
}
