package com.movietickets.ui;

import com.movietickets.dao.ActivityLogDao;
import com.movietickets.dao.BookingDao;
import com.movietickets.dao.MovieDao;
import com.movietickets.dao.PaymentDao;
import com.movietickets.dao.ScheduleDao;
import com.movietickets.dao.UserDao;
import com.movietickets.model.ActivityLog;
import com.movietickets.model.Booking;
import com.movietickets.model.Movie;
import com.movietickets.model.MovieSchedule;
import com.movietickets.model.Payment;
import com.movietickets.model.User;

import java.util.List;
import java.util.Scanner;

public class AdminMenu {
    private static final double DEFAULT_TICKET_PRICE = 250.00;

    private final UserDao userDao;
    private final MovieDao movieDao;
    private final ScheduleDao scheduleDao;
    private final BookingDao bookingDao;
    private final PaymentDao paymentDao;
    private final ActivityLogDao activityLogDao;
    private final Scanner scanner;

    public AdminMenu(UserDao userDao, Scanner scanner) {
        this.userDao = userDao;
        this.movieDao = new MovieDao();
        this.scheduleDao = new ScheduleDao();
        this.bookingDao = new BookingDao();
        this.paymentDao = new PaymentDao();
        this.activityLogDao = new ActivityLogDao();
        this.scanner = scanner;
    }

    public void start(User adminUser) {
        while (true) {
            System.out.println("\n==================================================");
            System.out.println("                 ADMIN DASHBOARD                  ");
            System.out.println("==================================================");
            System.out.println("Logged in as: " + adminUser.username() + " (" + adminUser.roles() + ")");
            System.out.println("[1] View All Users");
            System.out.println("[2] View Pending User Approvals");
            System.out.println("[3] Approve User Registration");
            System.out.println("[4] Add New User");
            System.out.println("[5] Update User Role and Status");
            System.out.println("[6] Delete User");
            System.out.println("[7] View All Movies / Add Movie");
            System.out.println("[8] View System Audit Logs");
            System.out.println("[9] Movie Schedules Management");
            System.out.println("[10] Bookings & Payments Management");
            System.out.println("[11] Logout");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    viewAllUsers();
                    break;
                case "2":
                    viewPendingUserApprovals();
                    break;
                case "3":
                    approveUserAccounts(adminUser);
                    break;
                case "4":
                    addNewUser();
                    break;
                case "5":
                    updateUserRoleAndStatus(adminUser);
                    break;
                case "6":
                    deleteUser(adminUser);
                    break;
                case "7":
                    manageMovies(adminUser);
                    break;
                case "8":
                    viewSystemAuditLogs();
                    break;
                case "9":
                    manageSchedules(adminUser);
                    break;
                case "10":
                    manageBookingsAndPayments(adminUser);
                    break;
                case "11":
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

    private void viewPendingUserApprovals() {
        List<User> pendingUsers = userDao.getPendingUsers();
        if (pendingUsers.isEmpty()) {
            System.out.println("\nNo pending user accounts.");
            return;
        }
        System.out.println("\n--- PENDING USER ACCOUNTS ---");
        printUserTable(pendingUsers);
    }

    private void approveUserAccounts(User adminUser) {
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

        boolean success = userDao.approveUser(adminUser.id(), targetId);
        if (success) {
            System.out.println("SUCCESS: User ID " + targetId + " has been successfully approved!");
        } else {
            System.out.println("Failed to approve user account.");
        }
    }

    private void addNewUser() {
        System.out.println("\n--- ADD NEW USER ---");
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
        String role = readValidRole();
        if (role == null) return;
        String status = readValidStatus();
        if (status == null) return;

        userDao.registerUser(username, password, role, status);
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

        if (targetId == currentAdmin.id()) {
            System.out.println("WARNING: Modifying the currently active admin account is restricted.");
            return;
        }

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

        boolean success = userDao.updateUserRoleAndStatus(currentAdmin.id(), targetId, newRole, newStatus);
        if (success) {
            System.out.println("SUCCESS: User ID " + targetId + " has been successfully updated!");
        } else {
            System.out.println("Failed to update user information.");
        }
    }

    private void deleteUser(User currentAdmin) {
        List<User> allUsers = userDao.getAllUsers();
        if (allUsers.isEmpty()) {
            System.out.println("\nNo registered users found.");
            return;
        }

        System.out.println("\n--- DELETE USER ---");
        printUserTable(allUsers);

        int targetId = readIntInput("Enter User ID to delete (or type '0' to cancel): ");
        if (targetId == 0) {
            System.out.println("Operation cancelled.");
            return;
        }

        if (targetId == currentAdmin.id()) {
            System.out.println("WARNING: Deleting the currently active admin account is restricted.");
            return;
        }

        boolean userExists = allUsers.stream().anyMatch(u -> u.id() == targetId);
        if (!userExists) {
            System.out.println("Error: User ID " + targetId + " does not exist.");
            return;
        }

        System.out.print("Confirm deletion of User ID " + targetId + "? (yes/no): ");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        if (userDao.deleteUser(currentAdmin.id(), targetId)) {
            System.out.println("SUCCESS: User ID " + targetId + " deleted.");
        } else {
            System.out.println("Failed to delete user (user may have linked records).");
        }
    }

    // ==========================================
    // OPTION 7: MOVIE MANAGEMENT IMPLEMENTATION
    // ==========================================
    private void manageMovies(User adminUser) {
        while (true) {
            System.out.println("\n=== MOVIE MANAGEMENT ===");
            System.out.println("[1] View All Movies");
            System.out.println("[2] Add New Movie");
            System.out.println("[0] Back to Admin Dashboard");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    viewAllMovies();
                    break;
                case "2":
                    addNewMovie(adminUser);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void viewAllMovies() {
        List<Movie> movies = movieDao.getAllMovies();
        if (movies.isEmpty()) {
            System.out.println("\nNo movies available in database.");
            return;
        }
        System.out.println("\n--- LIST OF MOVIES ---");
        printMovieTable(movies);
    }

    private void addNewMovie(User adminUser) {
        System.out.println("\n--- ADD NEW MOVIE ---");
        System.out.print("Enter Movie Title: ");
        String title = scanner.nextLine().trim();
        if (title.isEmpty()) {
            System.out.println("Error: Movie title cannot be empty.");
            return;
        }

        System.out.print("Enter Genre (e.g. Action, Comedy, Sci-Fi): ");
        String genre = scanner.nextLine().trim();

        int duration = readIntInput("Enter Duration in minutes (e.g. 120): ");
        if (duration <= 0) {
            System.out.println("Error: Duration must be a positive number.");
            return;
        }

        System.out.print("Enter Rating (e.g. G, PG, PG-13, R): ");
        String rating = scanner.nextLine().trim();

        boolean success = movieDao.addMovie(adminUser.id(), title, genre, duration, rating);
        if (success) {
            System.out.println("SUCCESS: Movie '" + title + "' added successfully!");
        } else {
            System.out.println("Failed to add movie to database.");
        }
    }

    // ==========================================
    // OPTION 9: MOVIE SCHEDULES MANAGEMENT
    // ==========================================
    private void manageSchedules(User adminUser) {
        while (true) {
            System.out.println("\n=== MOVIE SCHEDULES MANAGEMENT ===");
            System.out.println("[1] View All Schedules");
            System.out.println("[2] Add Movie Schedule");
            System.out.println("[0] Back to Admin Dashboard");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    printScheduleTable(scheduleDao.getAllSchedules());
                    break;
                case "2":
                    addSchedule(adminUser);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void addSchedule(User adminUser) {
        List<Movie> movies = movieDao.getAllMovies();
        if (movies.isEmpty()) {
            System.out.println("No movies available. Add a movie first.");
            return;
        }
        printMovieTable(movies);

        int movieId = readIntInput("Enter Movie ID (or '0' to cancel): ");
        if (movieId == 0) return;

        boolean validMovie = movies.stream().anyMatch(m -> m.movieId() == movieId);
        if (!validMovie) {
            System.out.println("Error: Movie ID " + movieId + " not found.");
            return;
        }

        System.out.print("Enter Screening Date (YYYY-MM-DD): ");
        String date = scanner.nextLine().trim();
        System.out.print("Enter Screening Time (HH:MM, e.g. 18:30): ");
        String time = scanner.nextLine().trim();
        int theater = readIntInput("Enter Theater Number: ");
        if (theater <= 0) {
            System.out.println("Error: Theater number must be positive.");
            return;
        }

        if (scheduleDao.addSchedule(adminUser.id(), movieId, date, time, theater)) {
            System.out.println("SUCCESS: Schedule added.");
        } else {
            System.out.println("Failed to add schedule.");
        }
    }

    // ==========================================
    // OPTION 10: BOOKINGS & PAYMENTS MANAGEMENT
    // ==========================================
    private void manageBookingsAndPayments(User adminUser) {
        while (true) {
            System.out.println("\n=== BOOKINGS & PAYMENTS MANAGEMENT ===");
            System.out.println("[1] View All Bookings");
            System.out.println("[2] Create Booking & Payment");
            System.out.println("[3] View All Payments");
            System.out.println("[0] Back to Admin Dashboard");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    printBookingTable(bookingDao.getAllBookings());
                    break;
                case "2":
                    createBookingWithPayment(adminUser.id(), adminUser.id());
                    break;
                case "3":
                    printPaymentTable(paymentDao.getAllPayments());
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    void createBookingWithPayment(int actorId, int bookingOwnerUserId) {
        List<MovieSchedule> schedules = scheduleDao.getAllSchedules();
        if (schedules.isEmpty()) {
            System.out.println("No movie schedules available.");
            return;
        }
        printScheduleTable(schedules);

        int scheduleId = readIntInput("Enter Schedule ID (or '0' to cancel): ");
        if (scheduleId == 0) return;

        MovieSchedule schedule = scheduleDao.getScheduleById(scheduleId);
        if (schedule == null) {
            System.out.println("Error: Schedule ID not found.");
            return;
        }

        System.out.print("Enter Seat Number(s) (e.g. A1, A2): ");
        String seatNumber = scanner.nextLine().trim();
        if (seatNumber.isEmpty()) {
            System.out.println("Error: Seat number cannot be empty.");
            return;
        }

        int quantity = readIntInput("Enter Ticket Quantity: ");
        if (quantity <= 0) {
            System.out.println("Error: Quantity must be greater than zero.");
            return;
        }

        double totalAmount = quantity * DEFAULT_TICKET_PRICE;
        System.out.printf("Total Amount (at %.2f/ticket): %.2f%n", DEFAULT_TICKET_PRICE, totalAmount);

        int bookingId = bookingDao.createBooking(
                bookingOwnerUserId,
                schedule.movieId(),
                scheduleId,
                seatNumber,
                quantity,
                totalAmount,
                "CONFIRMED"
        );

        if (bookingId > 0) {
            paymentDao.recordPayment(actorId, bookingId, totalAmount, "PAID");
            System.out.println("SUCCESS: Booking #" + bookingId + " confirmed and payment recorded!");
        } else {
            System.out.println("Failed to complete booking.");
        }
    }

    private void viewSystemAuditLogs() {
        while (true) {
            System.out.println("\n=== SYSTEM AUDIT LOGS MENU ===");
            System.out.println("[1] View All System Logs");
            System.out.println("[2] Filter Logs by User ID");
            System.out.println("[0] Back to Admin Dashboard");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    printAuditLogTable(activityLogDao.getAllLogs());
                    break;
                case "2":
                    int userId = readIntInput("Enter User ID to filter logs: ");
                    printAuditLogTable(activityLogDao.getLogsByUserId(userId));
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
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
            System.out.println("\nSelect Role:");
            System.out.println("[1] Admin");
            System.out.println("[2] Staff (Cashier)");
            System.out.println("[3] Customer");
            System.out.println("[0] Cancel");
            System.out.print("Choose role option: ");

            String input = scanner.nextLine().trim();
            if (input.equals("0")) return null;

            switch (input) {
                case "1": return "ADMIN";
                case "2": return "STAFF";
                case "3": return "CUSTOMER";
                default: System.out.println("Invalid choice. Please select 1, 2, 3, or 0 to cancel.");
            }
        }
    }

    private String readValidStatus() {
        while (true) {
            System.out.println("\nSelect Account Status:");
            System.out.println("[1] APPROVED");
            System.out.println("[2] PENDING");
            System.out.println("[0] Cancel");
            System.out.print("Choose status option: ");

            String input = scanner.nextLine().trim();
            if (input.equals("0")) return null;

            switch (input) {
                case "1": return "APPROVED";
                case "2": return "PENDING";
                default: System.out.println("Invalid choice. Please select 1, 2, or 0 to cancel.");
            }
        }
    }

    private void printUserTable(List<User> users) {
        String format = "| %-6s | %-20s | %-15s | %-12s |\n";
        String border = "+--------+----------------------+-----------------+--------------+";

        System.out.println("\n" + border);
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
        System.out.println(border + "\n");
    }

    private void printMovieTable(List<Movie> movies) {
        String format = "| %-10s | %-30s | %-18s | %-16s | %-8s |\n";
        String border = "+------------+--------------------------------+--------------------+------------------+----------+";

        System.out.println("\n" + border);
        System.out.printf(format, "Movie ID", "Title", "Genre", "Duration (mins)", "Rating");
        System.out.println(border);

        for (Movie movie : movies) {
            System.out.printf(format,
                    String.valueOf(movie.movieId()),
                    movie.movieTitle(),
                    movie.genre(),
                    String.valueOf(movie.duration()),
                    movie.rating()
            );
        }
        System.out.println(border + "\n");
    }

    private void printScheduleTable(List<MovieSchedule> schedules) {
        if (schedules.isEmpty()) {
            System.out.println("\nNo schedules found.");
            return;
        }
        String format = "| %-11s | %-8s | %-13s | %-13s | %-10s |\n";
        String border = "+-------------+----------+---------------+---------------+------------+";

        System.out.println("\n" + border);
        System.out.printf(format, "Schedule ID", "Movie ID", "Date", "Time", "Theater");
        System.out.println(border);

        for (MovieSchedule s : schedules) {
            System.out.printf(format,
                    String.valueOf(s.scheduleId()),
                    String.valueOf(s.movieId()),
                    s.screeningDate(),
                    s.screeningTime(),
                    String.valueOf(s.theaterNumber())
            );
        }
        System.out.println(border + "\n");
    }

    private void printBookingTable(List<Booking> bookings) {
        if (bookings.isEmpty()) {
            System.out.println("\nNo bookings found.");
            return;
        }
        String format = "| %-10s | %-7s | %-8s | %-11s | %-10s | %-5s | %-10s | %-12s |\n";
        String border = "+------------+---------+----------+-------------+------------+-------+------------+--------------+";

        System.out.println("\n" + border);
        System.out.printf(format, "Booking ID", "User ID", "Movie ID", "Schedule ID", "Seats", "Qty", "Total", "Status");
        System.out.println(border);

        for (Booking b : bookings) {
            System.out.printf(format,
                    String.valueOf(b.bookingId()),
                    String.valueOf(b.userId()),
                    String.valueOf(b.movieId()),
                    String.valueOf(b.scheduleId()),
                    b.seatNumber(),
                    String.valueOf(b.ticketQuantity()),
                    String.format("%.2f", b.totalAmount()),
                    b.bookingStatus()
            );
        }
        System.out.println(border + "\n");
    }

    private void printPaymentTable(List<Payment> payments) {
        if (payments.isEmpty()) {
            System.out.println("\nNo payments found.");
            return;
        }
        String format = "| %-10s | %-10s | %-12s | %-20s | %-12s |\n";
        String border = "+------------+------------+--------------+----------------------+--------------+";

        System.out.println("\n" + border);
        System.out.printf(format, "Payment ID", "Booking ID", "Amount Paid", "Payment Date", "Status");
        System.out.println(border);

        for (Payment p : payments) {
            System.out.printf(format,
                    String.valueOf(p.paymentId()),
                    String.valueOf(p.bookingId()),
                    String.format("%.2f", p.amountPaid()),
                    p.paymentDate(),
                    p.paymentStatus()
            );
        }
        System.out.println(border + "\n");
    }

    private void printAuditLogTable(List<ActivityLog> logs) {
        if (logs.isEmpty()) {
            System.out.println("\nNo audit log records found.");
            return;
        }

        String format = "| %-8s | %-9s | %-18s | %-48s | %-20s |\n";
        String border = "+----------+-----------+--------------------+--------------------------------------------------+----------------------+";

        System.out.println("\n" + border);
        System.out.printf(format, "Log ID", "User ID", "Action Type", "Description", "Timestamp");
        System.out.println(border);

        for (ActivityLog log : logs) {
            System.out.printf(format,
                    String.valueOf(log.logId()),
                    String.valueOf(log.userId()),
                    log.actionType(),
                    log.description(),
                    log.timestamp()
            );
        }
        System.out.println(border + "\n");
    }
}