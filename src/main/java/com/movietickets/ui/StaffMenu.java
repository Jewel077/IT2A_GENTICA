package com.movietickets.ui;

import com.movietickets.dao.BookingDao;
import com.movietickets.dao.MovieDao;
import com.movietickets.dao.PaymentDao;
import com.movietickets.dao.ScheduleDao;
import com.movietickets.model.Booking;
import com.movietickets.model.Movie;
import com.movietickets.model.MovieSchedule;
import com.movietickets.model.Payment;
import com.movietickets.model.User;

import java.util.List;
import java.util.Scanner;

public class StaffMenu {
    private static final double DEFAULT_TICKET_PRICE = 250.00;

    private final MovieDao movieDao = new MovieDao();
    private final ScheduleDao scheduleDao = new ScheduleDao();
    private final BookingDao bookingDao = new BookingDao();
    private final PaymentDao paymentDao = new PaymentDao();
    private final Scanner scanner;

    public StaffMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void start(User staffUser) {
        while (true) {
            System.out.println("\n==================================================");
            System.out.println("                STAFF / CASHIER MENU              ");
            System.out.println("==================================================");
            System.out.println("Logged in as: " + staffUser.username() + " (" + staffUser.roles() + ")");
            System.out.println("[1] View Movies & Schedules");
            System.out.println("[2] Create Ticket Booking & Record Payment");
            System.out.println("[3] View All Bookings");
            System.out.println("[4] View All Payments");
            System.out.println("[5] Logout");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    viewMoviesAndSchedules();
                    break;
                case "2":
                    createTicketBooking(staffUser);
                    break;
                case "3":
                    viewBookings();
                    break;
                case "4":
                    viewPayments();
                    break;
                case "5":
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void viewMoviesAndSchedules() {
        List<Movie> movies = movieDao.getAllMovies();
        System.out.println("\n--- MOVIES ---");
        if (movies.isEmpty()) {
            System.out.println("No movies available.");
        } else {
            for (Movie m : movies) {
                System.out.println(m);
            }
        }

        List<MovieSchedule> schedules = scheduleDao.getAllSchedules();
        System.out.println("\n--- SCHEDULES ---");
        if (schedules.isEmpty()) {
            System.out.println("No schedules available.");
        } else {
            for (MovieSchedule s : schedules) {
                System.out.println(s);
            }
        }
    }

    private void createTicketBooking(User staffUser) {
        List<MovieSchedule> schedules = scheduleDao.getAllSchedules();
        if (schedules.isEmpty()) {
            System.out.println("No schedules available for booking.");
            return;
        }
        for (MovieSchedule s : schedules) {
            System.out.println(s);
        }

        int customerId = readIntInput("Enter Customer User ID (or enter your own ID " + staffUser.id() + "): ");
        int scheduleId = readIntInput("Enter Schedule ID: ");
        MovieSchedule schedule = scheduleDao.getScheduleById(scheduleId);
        if (schedule == null) {
            System.out.println("Error: Schedule not found.");
            return;
        }

        System.out.print("Enter Seat Number(s): ");
        String seats = scanner.nextLine().trim();
        int qty = readIntInput("Enter Ticket Quantity: ");
        if (seats.isEmpty() || qty <= 0) {
            System.out.println("Error: Invalid seat or ticket quantity.");
            return;
        }

        double total = qty * DEFAULT_TICKET_PRICE;
        int bookingId = bookingDao.createBooking(customerId, schedule.movieId(), scheduleId, seats, qty, total, "CONFIRMED");
        if (bookingId > 0) {
            paymentDao.recordPayment(staffUser.id(), bookingId, total, "PAID");
            System.out.printf("SUCCESS: Booking #%d created. Total Paid: %.2f%n", bookingId, total);
        } else {
            System.out.println("Failed to create booking.");
        }
    }

    private void viewBookings() {
        List<Booking> bookings = bookingDao.getAllBookings();
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        for (Booking b : bookings) {
            System.out.println(b);
        }
    }

    private void viewPayments() {
        List<Payment> payments = paymentDao.getAllPayments();
        if (payments.isEmpty()) {
            System.out.println("No payments found.");
            return;
        }
        for (Payment p : payments) {
            System.out.println(p);
        }
    }

    private int readIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            }
        }
    }
}