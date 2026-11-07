package com.movietickets.dao;

import com.movietickets.model.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MovieDao {
    private final ActivityLogDao activityLogDao = new ActivityLogDao();

    public boolean addMovie(int adminId, String title, String genre, int duration, String rating) {
        String sql = "INSERT INTO movies (movie_title, genre, duration, rating) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, title);
            pstmt.setString(2, genre);
            pstmt.setInt(3, duration);
            pstmt.setString(4, rating.toUpperCase());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                activityLogDao.logAction(adminId, "MOVIE_CREATED", "Admin [" + adminId + "] added new movie: " + title);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Failed to add movie: " + e.getMessage());
        }
        return false;
    }

    public List<Movie> getAllMovies() {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT movie_id, movie_title, genre, duration, rating FROM movies";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                movies.add(new Movie(
                        rs.getInt("movie_id"),
                        rs.getString("movie_title"),
                        rs.getString("genre"),
                        rs.getInt("duration"),
                        rs.getString("rating")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Failed to retrieve movies: " + e.getMessage());
        }
        return movies;
    }
}