package com.movietickets.ui;

import com.movietickets.dao.BookingDao;
import com.movietickets.dao.MovieDao;
import com.movietickets.dao.PaymentDao;
import com.movietickets.dao.ScheduleDao;
import com.movietickets.model.Booking;
import com.movietickets.model.Movie;
import com.movietickets.model.MovieSchedule;
import com.movietickets.model.User;

import java.util.List;
import java.util.Scanner;

public class CustomerMenu {
    private static final double DEFAULT_TICKET_PRICE = 250.00;

    private final MovieDao movieDao = new MovieDao();
    private final ScheduleDao scheduleDao = new ScheduleDao();
    private final BookingDao bookingDao = new BookingDao();
    private final PaymentDao paymentDao = new PaymentDao();
    private final Scanner scanner;

    public CustomerMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void start(User customer) {
        while (true) {
            System.out.println("\n==================================================");
            System.out.println("                  CUSTOMER MENU                   ");
            System.out.println("==================================================");
            System.out.println("Logged in as: " + customer.username());
            System.out.println("[1] Browse Movies & Showtimes");
            System.out.println("[2] Book Movie Tickets");
            System.out.println("[3] View My Bookings");
            System.out.println("[4] Logout");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    browseMoviesAndSchedules();
                    break;
                case "2":
                    bookTickets(customer);
                    break;
                case "3":
                    viewMyBookings(customer);
                    break;
                case "4":
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void browseMoviesAndSchedules() {
        List<Movie> movies = movieDao.getAllMovies();
        System.out.println("\n--- AVAILABLE MOVIES ---");
        if (movies.isEmpty()) {
            System.out.println("No movies available.");
        } else {
            for (Movie m : movies) {
                System.out.println(m);
            }
        }

        List<MovieSchedule> schedules = scheduleDao.getAllSchedules();
        System.out.println("\n--- SHOWTIMES ---");
        if (schedules.isEmpty()) {
            System.out.println("No showtimes scheduled.");
        } else {
            for (MovieSchedule s : schedules) {
                System.out.println(s);
            }
        }
    }

    private void bookTickets(User customer) {
        List<MovieSchedule> schedules = scheduleDao.getAllSchedules();
        if (schedules.isEmpty()) {
            System.out.println("No showtimes available right now.");
            return;
        }
        for (MovieSchedule s : schedules) {
            System.out.println(s);
        }

        int scheduleId = readIntInput("Enter Schedule ID to book (or '0' to cancel): ");
        if (scheduleId == 0) return;

        MovieSchedule schedule = scheduleDao.getScheduleById(scheduleId);
        if (schedule == null) {
            System.out.println("Error: Schedule not found.");
            return;
        }

        System.out.print("Enter Seat Number(s) (e.g. B4, B5): ");
        String seats = scanner.nextLine().trim();
        int qty = readIntInput("Enter Ticket Quantity: ");
        if (seats.isEmpty() || qty <= 0) {
            System.out.println("Error: Invalid seat number or ticket quantity.");
            return;
        }

        double total = qty * DEFAULT_TICKET_PRICE;
        int bookingId = bookingDao.createBooking(customer.id(), schedule.movieId(), scheduleId, seats, qty, total, "CONFIRMED");
        if (bookingId > 0) {
            paymentDao.recordPayment(customer.id(), bookingId, total, "PAID");
            System.out.printf("SUCCESS: Booking #%d confirmed! Total Amount Paid: %.2f%n", bookingId, total);
        } else {
            System.out.println("Booking failed.");
        }
    }

    private void viewMyBookings(User customer) {
        List<Booking> bookings = bookingDao.getBookingsByUserId(customer.id());
        System.out.println("\n--- MY BOOKINGS ---");
        if (bookings.isEmpty()) {
            System.out.println("You have no bookings yet.");
            return;
        }
        for (Booking b : bookings) {
            System.out.println(b);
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