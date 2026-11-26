package com.movietickets.dao;

import com.movietickets.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PaymentDao {
    private final ActivityLogDao activityLogDao = new ActivityLogDao();

    public boolean recordPayment(int actorId, int bookingId, double amountPaid, String paymentStatus) {
        String sql = """
            INSERT INTO payments (booking_id, amount_paid, payment_status)
            VALUES (?, ?, ?)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookingId);
            pstmt.setDouble(2, amountPaid);
            pstmt.setString(3, paymentStatus.toUpperCase());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                activityLogDao.logAction(actorId, "PAYMENT_RECORDED",
                        "User [" + actorId + "] recorded payment of " + String.format("%.2f", amountPaid) +
                                " (" + paymentStatus.toUpperCase() + ") for Booking ID " + bookingId);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Failed to record payment: " + e.getMessage());
        }
        return false;
    }

    public List<Payment> getAllPayments() {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT payment_id, booking_id, amount_paid, payment_date, payment_status FROM payments ORDER BY payment_id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                payments.add(new Payment(
                        rs.getInt("payment_id"),
                        rs.getInt("booking_id"),
                        rs.getDouble("amount_paid"),
                        rs.getString("payment_date"),
                        rs.getString("payment_status")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Failed to retrieve payments: " + e.getMessage());
        }
        return payments;
    }
}