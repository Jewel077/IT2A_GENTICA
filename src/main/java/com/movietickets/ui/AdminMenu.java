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
            System.out.println("[3] Logout");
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

        System.out.print("\nEnter User ID to approve (or type '0' to cancel): ");
        String input = scanner.nextLine();

        int targetId;
        try {
            targetId = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Operation cancelled.");
            return;
        }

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