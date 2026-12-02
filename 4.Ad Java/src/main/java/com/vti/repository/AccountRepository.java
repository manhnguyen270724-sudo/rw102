package com.vti.repository;

import com.vti.entity.Account;
import com.vti.utils.HibernateUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class AccountRepository {

    private final HibernateUtils hibernateUtils;

    public AccountRepository() {
        this.hibernateUtils = HibernateUtils.getInstance();
    }

    // 1. Lấy danh sách tất cả Account
    public List<Account> getAllAccounts() {
        try (Session session = hibernateUtils.openSession()) {
            Query<Account> query = session.createQuery("FROM Account", Account.class);
            return query.list();
        }
    }

    // 2. Lấy Account theo ID
    public Account getAccountById(int id) {
        try (Session session = hibernateUtils.openSession()) {
            return session.get(Account.class, id);
        }
    }

    // 3. Thêm mới Account
    public void createAccount(Account account) {
        Session session = null;
        Transaction transaction = null;
        try {
            session = hibernateUtils.openSession();
            transaction = session.beginTransaction();

            session.save(account);

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }

    // 4. Cập nhật Account
    public void updateAccount(Account account) {
        Session session = null;
        Transaction transaction = null;
        try {
            session = hibernateUtils.openSession();
            transaction = session.beginTransaction();

            session.update(account);

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }

    // 5. Xóa Account theo ID
    public void deleteAccount(int id) {
        Session session = null;
        Transaction transaction = null;
        try {
            session = hibernateUtils.openSession();
            transaction = session.beginTransaction();

            Account account = session.get(Account.class, id);
            if (account != null) {
                session.delete(account);
            }

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }
}
