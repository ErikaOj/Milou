package aut.ap.dao;

import aut.ap.model.*;
import aut.ap.util.HibernateUtil;
import org.hibernate.*;
import org.hibernate.query.Query;

import java.util.*;

public class EmailDao {

    public void save(Email email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.save(email);
            tx.commit();
        }
    }

    public void update(Email email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.update(email);
            tx.commit();
        }
    }

    public Email findByCode(String code) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Email> query = session.createQuery(
                    "SELECT DISTINCT e FROM Email e " +
                            "JOIN FETCH e.recipients " +
                            "LEFT JOIN FETCH e.readUsers " +
                            "LEFT JOIN FETCH e.deletedByUsers " +
                            "WHERE e.code = :code", Email.class
            );
            query.setParameter("code", code);
            return query.uniqueResult();
        }
    }

    public List<Email> getReceivedEmails(User user) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Email> query = session.createQuery(
                    "SELECT DISTINCT e FROM Email e " +
                            "JOIN e.recipients r " +
                            "LEFT JOIN FETCH e.recipients " +
                            "LEFT JOIN FETCH e.readUsers " +
                            "LEFT JOIN FETCH e.deletedByUsers d " +
                            "WHERE r.id = :userId AND (:user NOT IN elements(e.deletedByUsers)) " +
                            "ORDER BY e.date DESC", Email.class
            );
            query.setParameter("userId", user.getId());
            query.setParameter("user", user);
            return query.list();
        }
    }

    public List<Email> getUnreadEmails(User user) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Email> query = session.createQuery(
                    "SELECT DISTINCT e FROM Email e " +
                            "JOIN e.recipients r " +
                            "LEFT JOIN FETCH e.recipients " +
                            "LEFT JOIN FETCH e.readUsers " +
                            "LEFT JOIN FETCH e.deletedByUsers d " +
                            "WHERE r.id = :userId AND (:user NOT IN elements(e.readUsers)) " +
                            "AND (:user NOT IN elements(e.deletedByUsers)) " +
                            "ORDER BY e.date DESC", Email.class
            );
            query.setParameter("userId", user.getId());
            query.setParameter("user", user);
            return query.list();
        }
    }

    public List<Email> getSentEmails(User user) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Email> query = session.createQuery(
                    "SELECT DISTINCT e FROM Email e " +
                            "JOIN FETCH e.recipients " +
                            "LEFT JOIN FETCH e.readUsers " +
                            "LEFT JOIN FETCH e.deletedByUsers " +
                            "WHERE e.sender.id = :userId " +
                            "ORDER BY e.date DESC", Email.class
            );
            query.setParameter("userId", user.getId());
            return query.list();
        }
    }

    public void markAsDeletedByRecipient(int emailId, int userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            Email email = session.get(Email.class, emailId);
            User user = session.get(User.class, userId);
            if (email != null && user != null) {
                email.getDeletedByUsers().add(user);
                session.update(email);
            }
            tx.commit();
        }
    }

    public List<Email> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Email", Email.class).list();
        }
    }

    public List<Email> findAllWithRecipientsAndReadUsers() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT DISTINCT e FROM Email e " +
                    "JOIN FETCH e.recipients " +
                    "LEFT JOIN FETCH e.readUsers " +
                    "LEFT JOIN FETCH e.deletedByUsers";
            return session.createQuery(hql, Email.class).list();
        }
    }
}
