package com.movietickets.model;

public record Booking(
        int bookingId,
        int userId,
        int movieId,
        int scheduleId,
        String seatNumber,
        int ticketQuantity,
        double totalAmount,
        String bookingStatus
) {
    @Override
    public String toString() {
        return String.format("[%d] User: %d | Movie: %d | Sched: %d | Seats: %s | Qty: %d | Total: %.2f | %s",
                bookingId, userId, movieId, scheduleId, seatNumber, ticketQuantity, totalAmount, bookingStatus);
    }
}