package com.vti.repository;

import com.vti.entity.Group;
import com.vti.utils.HibernateUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class GroupRepository {

    private final HibernateUtils hibernateUtils;

    public GroupRepository() {
        this.hibernateUtils = HibernateUtils.getInstance();
    }

    // 1. Lấy danh sách tất cả Group
    public List<Group> getAllGroups() {
        try (Session session = hibernateUtils.openSession()) {
            Query<Group> query = session.createQuery("FROM Group", Group.class);
            return query.list();
        }
    }

    // 2. Lấy Group theo ID
    public Group getGroupById(int id) {
        try (Session session = hibernateUtils.openSession()) {
            return session.get(Group.class, id);
        }
    }

    // 3. Thêm mới Group
    public void createGroup(Group group) {
        Session session = null;
        Transaction transaction = null;
        try {
            session = hibernateUtils.openSession();
            transaction = session.beginTransaction();

            session.save(group);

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

    // 4. Cập nhật Group
    public void updateGroup(Group group) {
        Session session = null;
        Transaction transaction = null;
        try {
            session = hibernateUtils.openSession();
            transaction = session.beginTransaction();

            session.update(group);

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

    // 5. Xóa Group theo ID
    public void deleteGroup(int id) {
        Session session = null;
        Transaction transaction = null;
        try {
            session = hibernateUtils.openSession();
            transaction = session.beginTransaction();

            Group group = session.get(Group.class, id);
            if (group != null) {
                session.delete(group);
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
