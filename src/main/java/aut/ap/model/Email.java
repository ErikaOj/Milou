package aut.ap.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "emails")
public class Email {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(unique = true, nullable = false, length = 6)
    private String code;

    @ManyToOne
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @ManyToMany
    @JoinTable(
            name = "email_recipients",
            joinColumns = @JoinColumn(name = "email_id"),
            inverseJoinColumns = @JoinColumn(name = "recipient_id")
    )
    private Set<User> recipients = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "email_read_users",
            joinColumns = @JoinColumn(name = "email_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> readUsers = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "email_deleted_users",
            joinColumns = @JoinColumn(name = "email_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> deletedByUsers = new HashSet<>();

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    @Column(nullable = false)
    private LocalDateTime date;

    public Email() {}

    public Email(String code, User sender, Set<User> recipients, String subject, String body, LocalDateTime date) {
        this.code = code;
        this.sender = sender;
        this.recipients = recipients;
        this.subject = subject;
        this.body = body;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }

    public User getSender() {
        return sender;
    }
    public void setSender(User sender) {
        this.sender = sender;
    }

    public Set<User> getRecipients() {
        return recipients;
    }
    public void setRecipients(Set<User> recipients) {
        this.recipients = recipients;
    }

    public Set<User> getReadUsers() {
        return readUsers;
    }
    public void setReadUsers(Set<User> readUsers) {
        this.readUsers = readUsers;
    }

    public Set<User> getDeletedByUsers() {
        return deletedByUsers;
    }
    public void setDeletedByUsers(Set<User> deletedByUsers) {
        this.deletedByUsers = deletedByUsers;
    }

    public String getSubject() {
        return subject;
    }
    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBody() {
        return body;
    }
    public void setBody(String body) {
        this.body = body;
    }

    public LocalDateTime getDate() {
        return date;
    }
    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}
