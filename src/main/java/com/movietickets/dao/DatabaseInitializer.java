package com.movietickets.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Migration check: if table has 'name' column in users, handle or notify if needed.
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