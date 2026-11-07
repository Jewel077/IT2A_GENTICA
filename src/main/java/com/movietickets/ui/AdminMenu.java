package com.movietickets.ui;

import com.movietickets.dao.UserDao;
import com.movietickets.model.User;

import java.util.List;
import java.util.Scanner;

public class AdminMenu {
    private final UserDao userDao;
    private final Scanner scanner;

    public AdminMenu(UserDao userDao, Scanner scanner) {
        this.userDao = userDao;
        this.scanner = scanner;
    }

    public void start(User adminUser) {
        while (true) {
            System.out.println("\n=== ADMIN DASHBOARD ===");
            System.out.println("[1] View All Users");
            System.out.println("[2] Approve User Accounts");
            System.out.println("[3] Update User Role and Status");
            System.out.println("[4] Logout");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    viewAllUsers();
                    break;
                case "2":
                    approveUserAccounts();
                    break;
                case "3":
                    updateUserRoleAndStatus(adminUser);
                    break;
                case "4":
                    System.out.println("Logging out from Admin Dashboard...");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void viewAllUsers() {
        List<User> users = userDao.getAllUsers();
        System.out.println("\n--- ALL REGISTERED USERS ---");
        printUserTable(users);
    }

    private void approveUserAccounts() {
        List<User> pendingUsers = userDao.getPendingUsers();
        if (pendingUsers.isEmpty()) {
            System.out.println("\nNo pending user accounts to approve.");
            return;
        }

        System.out.println("\n--- PENDING USER ACCOUNTS ---");
        printUserTable(pendingUsers);

        int targetId = readIntInput("Enter User ID to approve (or type '0' to cancel): ");
        if (targetId == 0) {
            System.out.println("Operation cancelled.");
            return;
        }

        boolean existsInPending = pendingUsers.stream().anyMatch(u -> u.id() == targetId);
        if (!existsInPending) {
            System.out.println("Error: User ID " + targetId + " not found in pending list.");
            return;
        }

        boolean success = userDao.approveUser(targetId);
        if (success) {
            System.out.println("SUCCESS: User ID " + targetId + " has been successfully approved!");
        } else {
            System.out.println("Failed to approve user account.");
        }
    }

    private void updateUserRoleAndStatus(User currentAdmin) {
        List<User> allUsers = userDao.getAllUsers();
        if (allUsers.isEmpty()) {
            System.out.println("\nNo registered users found.");
            return;
        }

        System.out.println("\n--- ALL REGISTERED USERS ---");
        printUserTable(allUsers);

        int targetId = readIntInput("Enter target User ID to update (or type '0' to cancel): ");
        if (targetId == 0) {
            System.out.println("Operation cancelled.");
            return;
        }

        // Self-edit restriction check
        if (targetId == currentAdmin.id()) {
            System.out.println("WARNING: Modifying the currently active admin account is restricted.");
            return;
        }

        // Verify user exists
        boolean userExists = allUsers.stream().anyMatch(u -> u.id() == targetId);
        if (!userExists) {
            System.out.println("Error: User ID " + targetId + " does not exist.");
            return;
        }

        String newRole = readValidRole();
        if (newRole == null) {
            System.out.println("Operation cancelled.");
            return;
        }

        String newStatus = readValidStatus();
        if (newStatus == null) {
            System.out.println("Operation cancelled.");
            return;
        }

        boolean success = userDao.updateUserRoleAndStatus(targetId, newRole, newStatus);
        if (success) {
            System.out.println("SUCCESS: User ID " + targetId + " has been successfully updated!");
        } else {
            System.out.println("Failed to update user information.");
        }
    }

    private int readIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid numeric input. Please enter numbers only.");
            }
        }
    }

    private String readValidRole() {
        while (true) {
            System.out.println("\nSelect New Role:");
            System.out.println("[1] Admin");
            System.out.println("[2] Staff (Cashier)");
            System.out.println("[3] Customer");
            System.out.println("[0] Cancel");
            System.out.print("Choose role option: ");

            String input = scanner.nextLine().trim();
            if (input.equals("0")) {
                return null;
            }

            switch (input) {
                case "1":
                    return "ADMIN";
                case "2":
                    return "STAFF";
                case "3":
                    return "CUSTOMER";
                default:
                    System.out.println("Invalid choice. Please select 1, 2, 3, or 0 to cancel.");
            }
        }
    }

    private String readValidStatus() {
        while (true) {
            System.out.println("\nSelect New Account Status:");
            System.out.println("[1] APPROVED");
            System.out.println("[2] PENDING");
            System.out.println("[0] Cancel");
            System.out.print("Choose status option: ");

            String input = scanner.nextLine().trim();
            if (input.equals("0")) {
                return null;
            }

            switch (input) {
                case "1":
                    return "APPROVED";
                case "2":
                    return "PENDING";
                default:
                    System.out.println("Invalid choice. Please select 1, 2, or 0 to cancel.");
            }
        }
    }

    private void printUserTable(List<User> users) {
        String format = "| %-5s | %-15s | %-12s | %-10s |\n";
        String border = "+-------+-----------------+--------------+------------+";

        System.out.println(border);
        System.out.printf(format, "ID", "Username", "Role", "Status");
        System.out.println(border);

        for (User user : users) {
            System.out.printf(format,
                    String.valueOf(user.id()),
                    user.username(),
                    user.roles(),
                    user.status()
            );
        }
        System.out.println(border);
    }
}