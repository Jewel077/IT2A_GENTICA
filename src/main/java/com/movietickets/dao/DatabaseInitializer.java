package com.movietickets.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() {
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                roles TEXT NOT NULL,
                status TEXT DEFAULT 'PENDING'
            );
        """;

        String createMoviesTable = """
            CREATE TABLE IF NOT EXISTS movies (
                movie_id INTEGER PRIMARY KEY AUTOINCREMENT,
                movie_title TEXT NOT NULL,
                genre TEXT,
                duration INTEGER,
                rating TEXT
            );
        """;

        String createSchedulesTable = """
            CREATE TABLE IF NOT EXISTS movie_schedules (
                schedule_id INTEGER PRIMARY KEY AUTOINCREMENT,
                movie_id INTEGER,
                screening_date TEXT,
                screening_time TEXT,
                theater_number INTEGER,
                FOREIGN KEY (movie_id) REFERENCES movies(movie_id)
            );
        """;

        String createBookingsTable = """
            CREATE TABLE IF NOT EXISTS bookings (
                booking_id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                movie_id INTEGER,
                schedule_id INTEGER,
                seat_number TEXT,
                ticket_quantity INTEGER,
                total_amount REAL,
                booking_status TEXT,
                FOREIGN KEY (user_id) REFERENCES users(id),
                FOREIGN KEY (movie_id) REFERENCES movies(movie_id),
                FOREIGN KEY (schedule_id) REFERENCES movie_schedules(schedule_id)
            );
        """;

        String createPaymentsTable = """
            CREATE TABLE IF NOT EXISTS payments (
                payment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                booking_id INTEGER,
                amount_paid REAL,
                payment_date TEXT,
                payment_status TEXT,
                FOREIGN KEY (booking_id) REFERENCES bookings(booking_id)
            );
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createUsersTable);
            stmt.execute(createMoviesTable);
            stmt.execute(createSchedulesTable);
            stmt.execute(createBookingsTable);
            stmt.execute(createPaymentsTable);

            System.out.println("-> Database tables initialized successfully.");
        } catch (SQLException e) {
            System.err.println("Failed to initialize database tables: " + e.getMessage());
        }
    }
}