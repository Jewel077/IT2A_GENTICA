package com.movietickets.ui;

import com.movietickets.dao.ActivityLogDao;
import com.movietickets.dao.UserDao;
import com.movietickets.model.User;

import java.util.Scanner;

public class Authentication {
    private final UserDao userDao;
    private final ActivityLogDao activityLogDao;
    private final Scanner scanner;

    public Authentication(UserDao userDao, Scanner scanner) {
        this.userDao = userDao;
        this.activityLogDao = new ActivityLogDao();
        this.scanner = scanner;
    }

    public void start() {
        while (true) {
            System.out.println("\n==================================================");
            System.out.println("               MOVIE TICKET SYSTEM                ");
            System.out.println("==================================================");
            System.out.println("[1] Register Account");
            System.out.println("[2] Login");
            System.out.println("[3] Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    register();
                    break;
                case "2":
                    login();
                    break;
                case "3":
                    System.out.println("Exiting... Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void register() {
        System.out.println("\n--- ACCOUNT REGISTRATION ---");
        System.out.print("Enter Username: ");
        String username = scanner.nextLine().trim();
        if (username.isEmpty()) {
            System.out.println("Error: Username cannot be empty.");
            return;
        }

        System.out.print("Enter Password: ");
        String password = scanner.nextLine().trim();
        if (password.isEmpty()) {
            System.out.println("Error: Password cannot be empty.");
            return;
        }

        String role = "CUSTOMER";
        while (true) {
            System.out.println("\nSelect Account Role:");
            System.out.println("[1] Customer");
            System.out.println("[2] Staff (Cashier)");
            System.out.println("[0] Cancel");
            System.out.print("Choose role: ");
            String roleChoice = scanner.nextLine().trim();
            if (roleChoice.equals("0")) {
                System.out.println("Registration cancelled.");
                return;
            } else if (roleChoice.equals("1")) {
                role = "CUSTOMER";
                break;
            } else if (roleChoice.equals("2")) {
                role = "STAFF";
                break;
            } else {
                System.out.println("Invalid option. Please select 1, 2, or 0.");
            }
        }

        userDao.registerUser(username, password, role, "PENDING");
    }

    private void login() {
        System.out.println("\n--- LOGIN ---");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        User user = userDao.login(username, password);
        if (user == null) {
            System.out.println("Error: Invalid username or password.");
            return;
        }

        if ("PENDING".equalsIgnoreCase(user.status())) {
            System.out.println("Access Denied: Your account is still PENDING admin approval.");
            activityLogDao.logAction(user.id(), "LOGIN_BLOCKED", "Pending user " + user.username() + " attempted login.");
            return;
        }

        if (!"APPROVED".equalsIgnoreCase(user.status())) {
            System.out.println("Access Denied: Account status is " + user.status() + ".");
            return;
        }

        System.out.println("\nWelcome, " + user.username() + "!");

        switch (user.roles().toUpperCase()) {
            case "ADMIN":
                new AdminMenu(userDao, scanner).start(user);
                break;
            case "STAFF":
                new StaffMenu(scanner).start(user);
                break;
            case "CUSTOMER":
            default:
                new CustomerMenu(scanner).start(user);
                break;
        }
    }
}