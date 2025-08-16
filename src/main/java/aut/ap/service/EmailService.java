package aut.ap.service;

import aut.ap.dao.*;
import aut.ap.model.*;
import aut.ap.util.CodeGenerator;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

public class EmailService {

    private final EmailDao emailDao = new EmailDao();
    private final UserDao userDao = new UserDao();

    public String sendEmail(User sender, List<String> recipientsInput, String subject, String body) {
        try {
            if (sender == null) throw new IllegalArgumentException("Sender cannot be null");
            if (recipientsInput == null || recipientsInput.isEmpty())
                throw new IllegalArgumentException("Recipients list is empty");
            if (subject == null || subject.isBlank())
                throw new IllegalArgumentException("Subject cannot be empty");
            if (body == null || body.isBlank())
                throw new IllegalArgumentException("Body cannot be empty");

            Set<User> recipients = new HashSet<>(parseRecipients(recipientsInput));
            if (recipients.isEmpty()) throw new IllegalArgumentException("No valid recipients found");

            String code = CodeGenerator.generateCode();
            Email email = new Email(code, sender, recipients, subject, body, LocalDateTime.now());
            emailDao.save(email);
            return code;
        } catch (Exception e) {
            System.out.println("Failed to send email: " + e.getMessage());
            return null;
        }
    }

    public void showEmails(User user, String type) {
        if (user == null) throw new IllegalArgumentException("User cannot be null");

        List<Email> emails = switch (type.toLowerCase()) {
            case "a" -> emailDao.getReceivedEmails(user);
            case "u" -> emailDao.getUnreadEmails(user);
            case "s" -> emailDao.getSentEmails(user);
            default -> throw new IllegalArgumentException("Invalid email type: " + type);
        };

        if (emails.isEmpty()) {
            System.out.println("No emails to show.");
            return;
        }

        for (Email e : emails) {
            String rec = e.getRecipients().stream()
                    .map(User::getEmail)
                    .collect(Collectors.joining(", "));
            System.out.printf("+ %s - %s (%s)\n",
                    type.equals("s") ? rec : e.getSender().getEmail(),
                    e.getSubject(), e.getCode());
        }
    }

    public void viewEmailByCode(User user, String code) {
        try {
            if (user == null) throw new IllegalArgumentException("User cannot be null");
            if (code == null || code.isBlank()) throw new IllegalArgumentException("Email code cannot be empty");

            Email email = emailDao.findByCode(code);
            if (email == null)
                throw new IllegalArgumentException("Email not found");

            if (!email.getSender().equals(user) && !email.getRecipients().contains(user))
                throw new IllegalArgumentException("You cannot read this email");

            if (email.getDeletedByUsers().contains(user))
                throw new IllegalArgumentException("This email has been deleted for you");

            String rec = email.getRecipients().stream()
                    .map(User::getEmail)
                    .collect(Collectors.joining(", "));

            System.out.println("Code: " + email.getCode());
            System.out.println("Recipient(s): " + rec);
            System.out.println("Subject: " + email.getSubject());
            System.out.println("Date: " + email.getDate());
            System.out.println("\n" + email.getBody());

            if (email.getRecipients().contains(user) && !email.getReadUsers().contains(user)) {
                email.getReadUsers().add(user);
                emailDao.update(email);
            }
        } catch (Exception e) {
            System.out.println("Failed to view email: " + e.getMessage());
        }
    }

    public String replyToEmail(User sender, String code, String body) {
        if (sender == null) throw new IllegalArgumentException("Sender cannot be null");
        if (body == null || body.isBlank()) throw new IllegalArgumentException("Body cannot be empty");

        try {
            Email original = emailDao.findByCode(code);
            if (original == null) throw new IllegalArgumentException("Original email not found");

            if (!original.getRecipients().contains(sender))
                throw new IllegalArgumentException("You cannot reply to this email");

            Set<User> allRecipients = new HashSet<>(original.getRecipients());
            allRecipients.add(original.getSender());
            allRecipients.remove(sender);

            if (allRecipients.isEmpty())
                throw new IllegalArgumentException("No recipients to reply to");

            String subject = "[Re] " + original.getSubject();
            String newCode = CodeGenerator.generateCode();
            Email reply = new Email(newCode, sender, allRecipients, subject, body, LocalDateTime.now());
            emailDao.save(reply);
            return newCode;
        } catch (IllegalArgumentException e) {
            System.out.println("Error replying to email: " + e.getMessage());
            return null;
        }
    }

    public String forwardEmail(User sender, String code, List<String> recipientsInput) {
        if (sender == null) throw new IllegalArgumentException("Sender cannot be null");
        if (recipientsInput == null || recipientsInput.isEmpty())
            throw new IllegalArgumentException("Recipients list is empty");

        try {
            Email original = emailDao.findByCode(code);
            if (original == null)
                throw new IllegalArgumentException("Email not found");

            if (!original.getRecipients().contains(sender) && !original.getSender().equals(sender))
                throw new IllegalArgumentException("You cannot forward this email");

            Set<User> recipients = new HashSet<>(parseRecipients(recipientsInput));
            if (recipients.isEmpty())
                throw new IllegalArgumentException("No valid recipients");

            String subject = "[Fw] " + original.getSubject();
            String newCode = CodeGenerator.generateCode();
            Email forwarded = new Email(newCode, sender, recipients, subject, original.getBody(), LocalDateTime.now());
            emailDao.save(forwarded);
            return newCode;
        } catch (IllegalArgumentException e) {
            System.out.println("Error forwarding email: " + e.getMessage());
            return null;
        }
    }

    public void deleteEmailForRecipient(User user, Email email) {
        if (user == null || email == null)
            throw new IllegalArgumentException("User or Email cannot be null");

        try {
            emailDao.markAsDeletedByRecipient(email.getId(), user.getId());
            System.out.println("Email deleted for recipient: " + user.getEmail());
        } catch (Exception e) {
            System.out.println("Failed to delete email: " + e.getMessage());
        }
    }

    public void deleteEmailByCode(User user, String code) {
        if (user == null || code == null || code.isBlank()) {
            System.out.println("User or code cannot be null/empty.");
            return;
        }

        try {
            Email email = emailDao.findByCode(code);
            if (email == null) {
                System.out.println("Email not found.");
                return;
            }

            if (!email.getRecipients().contains(user)) {
                System.out.println("You cannot delete this email.");
                return;
            }

            deleteEmailForRecipient(user, email);
        } catch (Exception e) {
            System.out.println("Failed to delete email: " + e.getMessage());
        }
    }


    private List<User> parseRecipients(List<String> input) {
        return input.stream()
                .map(this::normalizeEmail)
                .map(userDao::findByEmail)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private String normalizeEmail(String email) {
        if (!email.endsWith("@milou.com")) {
            return email + "@milou.com";
        }
        return email;
    }

    public List<Email> getUnreadEmails(User user) {
        if (user == null) throw new IllegalArgumentException("User cannot be null");
        List<Email> all = emailDao.findAllWithRecipientsAndReadUsers();
        return all.stream()
                .filter(e -> e.getRecipients().contains(user)
                        && !e.getReadUsers().contains(user)
                        && !e.getDeletedByUsers().contains(user))
                .sorted(Comparator.comparing(Email::getDate).reversed())
                .toList();
    }
}
