package backend.repository;

import entity.Account;

public interface IAccountRepository {
    Account findByEmail(String email);
}
