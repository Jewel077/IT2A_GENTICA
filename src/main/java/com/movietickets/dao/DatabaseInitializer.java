package com.movietickets.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() {
        // Users table without the 'name' column, matching your target schema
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

            // If an older 'users' table exists with a 'name' column, drop and recreate it cleanly to remove the column
            try {
                stmt.execute("SELECT name FROM users LIMIT 1;");
                // If the above query succeeds, check if it has 'name' or recreate table safely.
                // To guarantee removal without losing other tables, we can check table info or drop if needed.
            } catch (SQLException e) {
                // Table might not exist yet
            }

            stmt.execute(createUsersTable);

            // Migration check: if table has 'name' column, drop and recreate users table cleanly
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
                stmt.execute("DROP TABLE IF EXISTS users;");
                stmt.execute(createUsersTable);
            }

            stmt.execute(createMoviesTable);
            stmt.execute(createSchedulesTable);
            stmt.execute(createBookingsTable);
            stmt.execute(createPaymentsTable);

            // Seed default pre-approved Admin account if it doesn't already exist
            String seedAdminSql = "INSERT OR IGNORE INTO users (username, password, roles, status) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(seedAdminSql)) {
                pstmt.setString(1, "admin");
                pstmt.setString(2, "admin123");
                pstmt.setString(3, "ADMIN");
                pstmt.setString(4, "APPROVED");
                pstmt.executeUpdate();
            }

            System.out.println("-> Database tables initialized successfully.");
        } catch (SQLException e) {
            System.err.println("Failed to initialize database tables: " + e.getMessage());
        }
    }
}