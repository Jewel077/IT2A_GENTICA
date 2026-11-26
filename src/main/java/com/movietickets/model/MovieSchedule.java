package com.movietickets.model;

public record MovieSchedule(
        int scheduleId,
        int movieId,
        String screeningDate,
        String screeningTime,
        int theaterNumber
) {
    @Override
    public String toString() {
        return String.format("[%d] Movie ID: %d | Date: %s | Time: %s | Theater #%d",
                scheduleId, movieId, screeningDate, screeningTime, theaterNumber);
    }
}