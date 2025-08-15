package aut.ap;

import aut.ap.model.*;
import aut.ap.service.*;

import java.util.*;

public class Main {
    private static final Scanner scn = new Scanner(System.in);
    private static final AuthService authService = new AuthService();
    private static final EmailService emailService = new EmailService();
    private static User currentUser;

    public static void main(String[] args) {
        while (true) {
            System.out.print("[L]ogin, [S]ign up: ");
            String command = scn.nextLine().trim().toLowerCase();

            if (command.equals("l") || command.equals("login")) {
                login();
            } else if (command.equals("s") || command.equals("sign up")) {
                signUp();
            } else {
                System.out.println("Invalid command.");
            }
        }
    }

    private static void login() {
        System.out.print("Email: ");
        String email = normalizeEmail(scn.nextLine().trim());

        System.out.print("Password: ");
        String password = scn.nextLine().trim();

        User user = authService.login(email, password);
        if (user == null) {
            return;
        }

        currentUser = user;
        System.out.println("Welcome back, " + currentUser.getName() + "!");

        showUnreadEmails();

        while (true) {
            System.out.print("[S]end, [V]iew, [R]eply, [F]orward, [Q]uit: ");
            String action = scn.nextLine().trim().toLowerCase();

            switch (action) {
                case "s":
                case "send":
                    sendEmail();
                    break;
                case "v":
                case "view":
                    viewEmails();
                    break;
                case "r":
                case "reply":
                    replyEmail();
                    break;
                case "f":
                case "forward":
                    forwardEmail();
                    break;
                case "q":
                case "quit":
                    currentUser = null;
                    System.out.println("Logged out.");
                    return;
                default:
                    System.out.println("Invalid command.");
            }
        }
    }

    private static void signUp() {
        System.out.print("Name: ");
        String name = scn.nextLine().trim();

        System.out.print("Email: ");
        String email = normalizeEmail(scn.nextLine().trim());

        System.out.print("Password: ");
        String password = scn.nextLine().trim();

        boolean success = authService.register(new User(name, email, password));
        if (success) {
            System.out.println("Your new account is created.\nGo ahead and login!");
        }
    }

    private static void sendEmail() {
        System.out.print("Recipient(s) (comma separated): ");
        String[] recipientInputs = scn.nextLine().split(",");
        List<String> recipients = new ArrayList<>();
        for (String r : recipientInputs) {
            recipients.add(normalizeEmail(r.trim()));
        }

        System.out.print("Subject: ");
        String subject = scn.nextLine().trim();
        if (subject.length() > 255) {
            System.out.println("Subject too long.");
            return;
        }

        System.out.print("Body:\n");
        String body = scn.nextLine();

        String code = emailService.sendEmail(currentUser, recipients, subject, body);
        if (code != null) {
            System.out.println("Successfully sent your email.\nCode: " + code);
        }
    }

    private static void viewEmails() {
        System.out.print("[A]ll emails, [U]nread emails, [S]ent emails, Read by [C]ode: ");
        String option = scn.nextLine().trim().toLowerCase();

        switch (option) {
            case "a":
                emailService.showEmails(currentUser, "a");
                break;
            case "u":
                emailService.showEmails(currentUser, "u");
                break;
            case "s":
                emailService.showEmails(currentUser, "s");
                break;
            case "c":
                System.out.print("Code: ");
                String code = scn.nextLine().trim();
                emailService.viewEmailByCode(currentUser, code);
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    private static void replyEmail() {
        System.out.print("Code: ");
        String code = scn.nextLine().trim();

        System.out.print("Body:\n");
        String body = scn.nextLine();

        String codeReply = emailService.replyToEmail(currentUser, code, body);
        if (codeReply != null) {
            System.out.println("Successfully replied.\nCode: " + codeReply);
        }
    }

    private static void forwardEmail() {
        System.out.print("Code: ");
        String code = scn.nextLine().trim();

        System.out.print("Recipient(s) (comma separated): ");
        String[] recipientInputs = scn.nextLine().split(",");
        List<String> recipients = new ArrayList<>();
        for (String r : recipientInputs) {
            recipients.add(normalizeEmail(r.trim()));
        }

        String codeForward = emailService.forwardEmail(currentUser, code, recipients);
        if (codeForward != null) {
            System.out.println("Successfully forwarded your email.\nCode: " + codeForward);
        }
    }

    private static void showUnreadEmails() {
        List<Email> unread = emailService.getUnreadEmails(currentUser);
        if (unread.isEmpty()) {
            System.out.println("No unread emails.");
        } else {
            System.out.println("Unread emails:");
            for (Email e : unread) {
                System.out.printf("+ %s - %s (%s)\n", e.getSender().getEmail(), e.getSubject(), e.getCode());
            }
        }
    }

    private static String normalizeEmail(String email) {
        if (!email.endsWith("@milou.com")) {
            return email + "@milou.com";
        }
        return email;
    }
}
