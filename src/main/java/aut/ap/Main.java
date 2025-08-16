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
            System.out.print("[S]end, [V]iew, [R]eply, [F]orward, [D]elete, [Q]uit: ");
            String action = scn.nextLine().trim().toLowerCase();

            switch (action) {
                case "s":
                case "send":
                    System.out.print("Recipients (comma separated): ");
                    List<String> recipients = Arrays.stream(scn.nextLine().split(","))
                            .map(String::trim)
                            .toList();

                    System.out.print("Subject: ");
                    String subject = scn.nextLine();

                    System.out.print("Body: ");
                    String body = scn.nextLine();

                    String code = emailService.sendEmail(currentUser, recipients, subject, body);
                    if (code != null) System.out.println("Email sent! Code: " + code);
                    break;

                case "v":
                case "view":
                    boolean inViewMenu = true;
                    while (inViewMenu) {
                        System.out.print("View [A]ll emails, [U]nread emails, [S]ent emails, Read by [C]ode, [B]ack: ");
                        String type = scn.nextLine().trim().toLowerCase();

                        switch (type) {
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
                                System.out.print("Enter code to view email: ");
                                String codeToRead = scn.nextLine().trim();
                                emailService.viewEmailByCode(currentUser, codeToRead);
                                break;
                            case "b":
                                inViewMenu = false;
                                break;
                            default:
                                System.out.println("Invalid option. Try again.");
                                break;
                        }
                    }
                    break;


                case "r":
                case "reply":
                    System.out.print("Enter code of email to reply: ");
                    String replyCode = scn.nextLine().trim();

                    System.out.print("Reply body: ");
                    String replyBody = scn.nextLine();

                    String replyCodeResult = emailService.replyToEmail(currentUser, replyCode, replyBody);
                    if (replyCodeResult != null) System.out.println("Replied! New code: " + replyCodeResult);
                    break;

                case "f":
                case "forward":
                    System.out.print("Enter code of email to forward: ");
                    String forwardCode = scn.nextLine().trim();

                    System.out.print("Recipients (comma separated): ");
                    List<String> forwardRecipients = Arrays.stream(scn.nextLine().split(","))
                            .map(String::trim)
                            .toList();

                    String forwardCodeResult = emailService.forwardEmail(currentUser, forwardCode, forwardRecipients);
                    if (forwardCodeResult != null) System.out.println("Forwarded! New code: " + forwardCodeResult);
                    break;

                case "d":
                case "delete":
                    System.out.print("Enter code of email to delete: ");
                    String codeToDelete = scn.nextLine().trim();
                    emailService.deleteEmailByCode(currentUser, codeToDelete);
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
