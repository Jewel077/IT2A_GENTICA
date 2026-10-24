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
            System.out.println("\n=== Movie Ticket System ===");
            System.out.println("1. Register");
            System.out.println("2. Log In");
            System.out.println("3. Exit");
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
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        System.out.print("Enter role (ADMIN, STAFF, CASHIER, CUSTOMER): ");
        String role = scanner.nextLine();

        userDao.registerUser(username, password, role);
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
        switch (role) {
            case "ADMIN":
                System.out.println("-> Redirecting to Admin Dashboard...");
                break;
            case "STAFF":
            case "CASHIER":
                System.out.println("-> Redirecting to Staff/Cashier Dashboard...");
                break;
            case "CUSTOMER":
                System.out.println("-> Redirecting to Customer Dashboard...");
                break;
            default:
                System.out.println("-> No specific menu found for role: " + role);
        }
    }
}