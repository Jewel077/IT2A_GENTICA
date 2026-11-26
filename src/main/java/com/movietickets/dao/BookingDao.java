package com.movietickets.dao;

import com.movietickets.model.Booking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BookingDao {
    private final ActivityLogDao activityLogDao = new ActivityLogDao();

    public int createBooking(int userId, int movieId, int scheduleId, String seatNumber,
                             int ticketQuantity, double totalAmount, String bookingStatus) {
        String sql = """
            INSERT INTO bookings (user_id, movie_id, schedule_id, seat_number, ticket_quantity, total_amount, booking_status)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, movieId);
            pstmt.setInt(3, scheduleId);
            pstmt.setString(4, seatNumber);
            pstmt.setInt(5, ticketQuantity);
            pstmt.setDouble(6, totalAmount);
            pstmt.setString(7, bookingStatus.toUpperCase());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                int generatedId = -1;
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedId = keys.getInt(1);
                    }
                }
                activityLogDao.logAction(userId, "BOOKING_CREATED",
                        "User [" + userId + "] booked " + ticketQuantity + " ticket(s) [" + seatNumber + "] for Schedule ID " + scheduleId);
                return generatedId;
            }
        } catch (SQLException e) {
            System.err.println("Failed to create booking: " + e.getMessage());
        }
        return -1;
    }

    public List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        String sql = """
            SELECT booking_id, user_id, movie_id, schedule_id, seat_number, ticket_quantity, total_amount, booking_status
            FROM bookings ORDER BY booking_id DESC
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                bookings.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Failed to retrieve bookings: " + e.getMessage());
        }
        return bookings;
    }

    public List<Booking> getBookingsByUserId(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = """
            SELECT booking_id, user_id, movie_id, schedule_id, seat_number, ticket_quantity, total_amount, booking_status
            FROM bookings WHERE user_id = ? ORDER BY booking_id DESC
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to retrieve bookings for user " + userId + ": " + e.getMessage());
        }
        return bookings;
    }

    public Booking getBookingById(int bookingId) {
        String sql = """
            SELECT booking_id, user_id, movie_id, schedule_id, seat_number, ticket_quantity, total_amount, booking_status
            FROM bookings WHERE booking_id = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookingId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to find booking: " + e.getMessage());
        }
        return null;
    }

    public boolean updateBookingStatus(int actorId, int bookingId, String newStatus) {
        String sql = "UPDATE bookings SET booking_status = ? WHERE booking_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newStatus.toUpperCase());
            pstmt.setInt(2, bookingId);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                activityLogDao.logAction(actorId, "BOOKING_UPDATED",
                        "User [" + actorId + "] set Booking ID " + bookingId + " status to " + newStatus.toUpperCase());
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Failed to update booking status: " + e.getMessage());
        }
        return false;
    }

    private Booking mapRow(ResultSet rs) throws SQLException {
        return new Booking(
                rs.getInt("booking_id"),
                rs.getInt("user_id"),
                rs.getInt("movie_id"),
                rs.getInt("schedule_id"),
                rs.getString("seat_number"),
                rs.getInt("ticket_quantity"),
                rs.getDouble("total_amount"),
                rs.getString("booking_status")
        );
    }
}