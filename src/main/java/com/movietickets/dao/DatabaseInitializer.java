package com.movietickets.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL UNIQUE,
                    password TEXT NOT NULL,
                    roles TEXT NOT NULL DEFAULT 'CUSTOMER',
                    status TEXT NOT NULL DEFAULT 'PENDING'
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS movies (
                    movie_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    movie_title TEXT NOT NULL,
                    genre TEXT NOT NULL,
                    duration INTEGER NOT NULL,
                    rating TEXT NOT NULL
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS activity_logs (
                    log_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    action_type TEXT NOT NULL,
                    description TEXT NOT NULL,
                    timestamp TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                    FOREIGN KEY (user_id) REFERENCES users(id)
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS movie_schedules (
                    schedule_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    movie_id INTEGER NOT NULL,
                    screening_date TEXT NOT NULL,
                    screening_time TEXT NOT NULL,
                    theater_number INTEGER NOT NULL,
                    FOREIGN KEY (movie_id) REFERENCES movies(movie_id) ON DELETE CASCADE
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS bookings (
                    booking_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    movie_id INTEGER NOT NULL,
                    schedule_id INTEGER NOT NULL,
                    seat_number TEXT NOT NULL,
                    ticket_quantity INTEGER NOT NULL,
                    total_amount REAL NOT NULL,
                    booking_status TEXT NOT NULL DEFAULT 'CONFIRMED',
                    FOREIGN KEY (user_id) REFERENCES users(id),
                    FOREIGN KEY (movie_id) REFERENCES movies(movie_id),
                    FOREIGN KEY (schedule_id) REFERENCES movie_schedules(schedule_id)
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS payments (
                    payment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    booking_id INTEGER NOT NULL,
                    amount_paid REAL NOT NULL,
                    payment_date TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                    payment_status TEXT NOT NULL DEFAULT 'PAID',
                    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE
                );
            """);

            // Migration check: if table has 'name' column in users, notify if needed.
            boolean hasNameColumn = false;
            try (var rs = stmt.executeQuery("PRAGMA table_info(users);")) {
                while (rs.next()) {
                    if ("name".equalsIgnoreCase(rs.getString("name"))) {
                        hasNameColumn = true;
                        break;
                    }
                }
            }

            if (hasNameColumn) {
                System.out.println("-> Notice: 'users' table contains 'name' column. Ensure manual schema matches proposal.");
            }

            // Seed default pre-approved Admin account if it doesn't already exist
            String seedAdminSql = "INSERT OR IGNORE INTO users (username, password, roles, status) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(seedAdminSql)) {
                pstmt.setString(1, "admin");
                pstmt.setString(2, "admin123");
                pstmt.setString(3, "ADMIN");
                pstmt.setString(4, "APPROVED");
                pstmt.executeUpdate();
            }

            System.out.println("-> Database connection verified and ready.");
        } catch (SQLException e) {
            System.err.println("Failed during database initialization check: " + e.getMessage());
        }
    }
}