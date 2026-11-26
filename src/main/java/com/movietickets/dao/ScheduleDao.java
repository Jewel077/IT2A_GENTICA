package com.movietickets.dao;

import com.movietickets.model.MovieSchedule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ScheduleDao {
    private final ActivityLogDao activityLogDao = new ActivityLogDao();

    public boolean addSchedule(int adminId, int movieId, String screeningDate, String screeningTime, int theaterNumber) {
        String sql = """
            INSERT INTO movie_schedules (movie_id, screening_date, screening_time, theater_number)
            VALUES (?, ?, ?, ?)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, movieId);
            pstmt.setString(2, screeningDate);
            pstmt.setString(3, screeningTime);
            pstmt.setInt(4, theaterNumber);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                activityLogDao.logAction(adminId, "SCHEDULE_CREATED",
                        "Admin [" + adminId + "] scheduled Movie ID " + movieId + " on " + screeningDate + " " + screeningTime + " (Theater " + theaterNumber + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Failed to add schedule: " + e.getMessage());
        }
        return false;
    }

    public List<MovieSchedule> getAllSchedules() {
        List<MovieSchedule> schedules = new ArrayList<>();
        String sql = "SELECT schedule_id, movie_id, screening_date, screening_time, theater_number FROM movie_schedules ORDER BY screening_date, screening_time";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                schedules.add(new MovieSchedule(
                        rs.getInt("schedule_id"),
                        rs.getInt("movie_id"),
                        rs.getString("screening_date"),
                        rs.getString("screening_time"),
                        rs.getInt("theater_number")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Failed to load schedules: " + e.getMessage());
        }
        return schedules;
    }

    public MovieSchedule getScheduleById(int scheduleId) {
        String sql = "SELECT schedule_id, movie_id, screening_date, screening_time, theater_number FROM movie_schedules WHERE schedule_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, scheduleId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new MovieSchedule(
                            rs.getInt("schedule_id"),
                            rs.getInt("movie_id"),
                            rs.getString("screening_date"),
                            rs.getString("screening_time"),
                            rs.getInt("theater_number")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to find schedule: " + e.getMessage());
        }
        return null;
    }
}