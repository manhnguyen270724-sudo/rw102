package com.vti.repository;

import com.vti.entity.Department;
import com.vti.utils.HibernateUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class DepartmentRepository {

    private final HibernateUtils hibernateUtils;

    public DepartmentRepository() {
        this.hibernateUtils = HibernateUtils.getInstance();
    }

    // 1. Lấy danh sách tất cả Department
    public List<Department> getAllDepartments() {
        try (Session session = hibernateUtils.openSession()) {
            Query<Department> query = session.createQuery("FROM Department", Department.class);
            return query.list();
        }
    }

    // 2. Lấy Department theo ID
    public Department getDepartmentById(int id) {
        try (Session session = hibernateUtils.openSession()) {
            return session.get(Department.class, id);
        }
    }

    // 3. Thêm mới Department
    public void createDepartment(Department department) {
        Session session = null;
        Transaction transaction = null;
        try {
            session = hibernateUtils.openSession();
            transaction = session.beginTransaction();

            session.save(department);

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

    // 4. Cập nhật Department
    public void updateDepartment(Department department) {
        Session session = null;
        Transaction transaction = null;
        try {
            session = hibernateUtils.openSession();
            transaction = session.beginTransaction();

            session.update(department);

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

    // 5. Xóa Department theo ID
    public void deleteDepartment(int id) {
        Session session = null;
        Transaction transaction = null;
        try {
            session = hibernateUtils.openSession();
            transaction = session.beginTransaction();

            Department department = session.get(Department.class, id);
            if (department != null) {
                session.delete(department);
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
