package com.movietickets.model;

public record Movie(int movieId, String movieTitle, String genre, int duration, String rating) {
    @Override
    public String toString() {
        return String.format("[%d] %s (%s) - %d mins | Rating: %s", movieId, movieTitle, genre, duration, rating);
    }
}