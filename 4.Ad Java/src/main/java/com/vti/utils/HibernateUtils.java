package com.vti.utils;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Lớp tiện ích giúp khởi tạo SessionFactory (chỉ tạo 1 lần duy nhất) và mở Session.
 */
public class HibernateUtils {

    private static HibernateUtils instance;
    private final SessionFactory sessionFactory;

    private HibernateUtils() {
        Configuration configuration = new Configuration();
        configuration.configure("hibernate.cfg.xml");
        this.sessionFactory = configuration.buildSessionFactory();
    }

    public static HibernateUtils getInstance() {
        if (instance == null) {
            instance = new HibernateUtils();
        }
        return instance;
    }

    public Session openSession() {
        return sessionFactory.openSession();
    }

    public void closeFactory() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}
