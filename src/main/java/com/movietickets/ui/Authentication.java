package com.movietickets.ui;

import com.movietickets.dao.UserDao;
import com.movietickets.model.User;

import java.util.Scanner;

public class Authentication {
    private final UserDao userDao;
    private final Scanner scanner;

    public Authentication(UserDao userDao, Scanner scanner) {
        this.userDao = userDao;
        this.scanner = scanner;
    }

    public void start() {
        while (true) {
            System.out.println("\n=== MOVIE TICKET SYSTEM ===");
            System.out.println("[1] Register Account");
            System.out.println("[2] Login");
            System.out.println("[3] Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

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
        System.out.println("\n--- USER REGISTRATION ---");
        System.out.print("Enter Username: ");
        String username = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        System.out.println("\nSelect Role:");
        System.out.println("[1] Admin");
        System.out.println("[2] Staff (Cashier)");
        System.out.println("[3] Customer");
        System.out.print("Choose role: ");
        String roleChoice = scanner.nextLine();

        String role;
        switch (roleChoice) {
            case "1":
                role = "ADMIN";
                break;
            case "2":
                role = "STAFF (CASHIER)";
                break;
            case "3":
                role = "CUSTOMER";
                break;
            default:
                System.out.println("Invalid role choice. Defaulting to CUSTOMER.");
                role = "CUSTOMER";
        }

        userDao.registerUser(username, password, role, "PENDING");
    }

    private void login() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        User user = userDao.login(username, password);

        if (user == null) {
            System.out.println("Login failed: Invalid credentials.");
            return;
        }

        if ("PENDING".equalsIgnoreCase(user.status())) {
            System.out.println("Your account is pending approval by an administrator.");
            return;
        }

        System.out.println("Login successful! Welcome, " + user.username() + " (" + user.roles() + ")");

        String role = user.roles().toUpperCase();
        if (role.contains("ADMIN")) {
            AdminMenu adminMenu = new AdminMenu(userDao, scanner);
            adminMenu.start(user);
        } else if (role.contains("STAFF") || role.contains("CASHIER")) {
            System.out.println("-> Redirecting to Staff/Cashier Dashboard...");
        } else if (role.contains("CUSTOMER")) {
            System.out.println("-> Redirecting to Customer Dashboard...");
        } else {
            System.out.println("-> No specific menu found for role: " + role);
        }
    }
}