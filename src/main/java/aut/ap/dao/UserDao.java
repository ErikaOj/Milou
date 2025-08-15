package aut.ap.dao;

import aut.ap.model.User;
import aut.ap.util.HibernateUtil;
import org.hibernate.*;
import org.hibernate.query.Query;

public class UserDao {

    public void saveUser(User user) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.save(user);
            tx.commit();
        }
    }

    public User findByEmail(String email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<User> query = session.createQuery("FROM User WHERE email = :email", User.class);
            query.setParameter("email", email.toLowerCase());
            return query.uniqueResult();
        }
    }
}
