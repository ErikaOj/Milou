package aut.ap.service;

import aut.ap.model.User;
import aut.ap.util.HibernateUtil;
import org.hibernate.*;
import org.hibernate.query.Query;

public class AuthService {

    private void checkPassword(String password) {
        if (password == null || password.isEmpty())
            throw new IllegalArgumentException("Password cannot be empty");
        if (password.length() < 8)
            throw new IllegalArgumentException("Password must be at least 8 characters");
    }

    public boolean register(User user) {
        if (user == null)
            throw new IllegalArgumentException("User cannot be null");

        checkPassword(user.getPassword());

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<User> query = session.createQuery("FROM User WHERE email = :email", User.class);
            query.setParameter("email", user.getEmail().toLowerCase());
            if (!query.list().isEmpty()) {
                System.out.println("An account with this email already exists.");
                return false;
            }

            Transaction tx = session.beginTransaction();
            user.setEmail(user.getEmail().toLowerCase());
            session.persist(user);
            tx.commit();
            System.out.println("User registered successfully.");
            return true;
        }
    }

    public User login(String email, String password) {
        if (email == null || email.isEmpty())
            throw new IllegalArgumentException("Email cannot be empty");

        checkPassword(password);

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<User> query = session.createQuery("FROM User WHERE email = :email", User.class);
            query.setParameter("email", email.toLowerCase());
            User user = query.uniqueResult();

            if (user == null) {
                System.out.println("No account found with this email.");
                return null;
            }

            if (!user.getPassword().equals(password)) {
                System.out.println("Incorrect password.");
                return null;
            }

            return user;
        } catch (Exception e) {
            System.out.println("Error during login: " + e.getMessage());
            return null;
        }
    }

}
