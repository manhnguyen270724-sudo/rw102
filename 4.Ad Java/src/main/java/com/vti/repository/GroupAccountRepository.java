package com.vti.repository;

import com.vti.entity.GroupAccount;
import com.vti.entity.GroupAccountId;
import com.vti.utils.HibernateUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class GroupAccountRepository {

    private final HibernateUtils hibernateUtils;

    public GroupAccountRepository() {
        this.hibernateUtils = HibernateUtils.getInstance();
    }

    // 1. Lấy danh sách tất cả GroupAccount
    public List<GroupAccount> getAllGroupAccounts() {
        try (Session session = hibernateUtils.openSession()) {
            Query<GroupAccount> query = session.createQuery("FROM GroupAccount", GroupAccount.class);
            return query.list();
        }
    }

    // 2. Lấy GroupAccount theo khóa chính phức hợp (groupId, accountId)
    public GroupAccount getGroupAccountById(int groupId, int accountId) {
        try (Session session = hibernateUtils.openSession()) {
            GroupAccountId id = new GroupAccountId(groupId, accountId);
            return session.get(GroupAccount.class, id);
        }
    }

    // 3. Thêm mới GroupAccount (thêm Account vào Group)
    public void createGroupAccount(GroupAccount groupAccount) {
        Session session = null;
        Transaction transaction = null;
        try {
            session = hibernateUtils.openSession();
            transaction = session.beginTransaction();

            session.save(groupAccount);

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

    // 4. Cập nhật GroupAccount (ví dụ: cập nhật ngày tham gia joinDate)
    public void updateGroupAccount(GroupAccount groupAccount) {
        Session session = null;
        Transaction transaction = null;
        try {
            session = hibernateUtils.openSession();
            transaction = session.beginTransaction();

            session.update(groupAccount);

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

    // 5. Xóa GroupAccount theo (groupId, accountId)
    public void deleteGroupAccount(int groupId, int accountId) {
        Session session = null;
        Transaction transaction = null;
        try {
            session = hibernateUtils.openSession();
            transaction = session.beginTransaction();

            GroupAccountId id = new GroupAccountId(groupId, accountId);
            GroupAccount groupAccount = session.get(GroupAccount.class, id);
            if (groupAccount != null) {
                session.delete(groupAccount);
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
