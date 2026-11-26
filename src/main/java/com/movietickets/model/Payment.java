package com.movietickets.model;

public record Payment(
        int paymentId,
        int bookingId,
        double amountPaid,
        String paymentDate,
        String paymentStatus
) {
    @Override
    public String toString() {
        return String.format("[%d] Booking ID: %d | Paid: %.2f | Date: %s | %s",
                paymentId, bookingId, amountPaid, paymentDate, paymentStatus);
    }
}