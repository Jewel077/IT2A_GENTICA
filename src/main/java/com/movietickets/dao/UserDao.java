package com.movietickets.dao;

import com.movietickets.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDao {
    private final ActivityLogDao activityLogDao = new ActivityLogDao();

    public boolean registerUser(String username, String password, String roles, String status) {
        String sql = "INSERT INTO users(username, password, roles, status) VALUES(?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, roles.toUpperCase());
            pstmt.setString(4, status.toUpperCase());
            pstmt.executeUpdate();
            System.out.println("Registration successful! Your account status is PENDING approval.");
            return true;
        } catch (SQLException e) {
            System.err.println("Failed: " + e.getMessage());
            return false;
        }
    }

    public User login(String username, String password) {
        String sql = "SELECT id, username, password, roles, status FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("roles"),
                            rs.getString("status")
                    );

                    // Block pending users from logging in
                    if ("PENDING".equalsIgnoreCase(user.status())) {
                        return user; // Returns user so Authentication can catch and deny login
                    }

                    // Log successful login
                    activityLogDao.logAction(user.id(), "AUTHENTICATION", "User " + user.username() + " (ID: " + user.id() + ") logged in.");
                    return user;
                }
            }
        } catch (SQLException e) {
            System.err.println("Login Query Failed: " + e.getMessage());
        }
        return null;
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, username, password, roles, status FROM users";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                users.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("roles"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Failed to retrieve users: " + e.getMessage());
        }
        return users;
    }

    public List<User> getPendingUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, username, password, roles, status FROM users WHERE status = 'PENDING'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                users.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("roles"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Failed to retrieve pending users: " + e.getMessage());
        }
        return users;
    }

    public boolean approveUser(int adminId, int userId) {
        String sql = "UPDATE users SET status = 'APPROVED' WHERE id = ?;";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                activityLogDao.logAction(adminId, "USER_APPROVED", "Admin [" + adminId + "] approved account for User ID " + userId);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Failed to approve user: " + e.getMessage());
        }
        return false;
    }

    public boolean updateUserRoleAndStatus(int adminId, int userId, String newRole, String newStatus) {
        String sql = "UPDATE users SET roles = ?, status = ? WHERE id = ?;";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newRole.toUpperCase());
            pstmt.setString(2, newStatus.toUpperCase());
            pstmt.setInt(3, userId);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                activityLogDao.logAction(adminId, "USER_UPDATED", "Admin [" + adminId + "] changed role of User " + userId + " to " + newRole.toUpperCase());
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Failed to update user role and status: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteUser(int adminId, int userId) {
        String sql = "DELETE FROM users WHERE id = ?;";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                activityLogDao.logAction(adminId, "USER_DELETED", "Admin [" + adminId + "] deleted User ID " + userId);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Failed to delete user: " + e.getMessage());
        }
        return false;
    }
}