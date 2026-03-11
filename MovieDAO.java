package com.cineportal.dao;

import com.cineportal.model.Movie;
import com.cineportal.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MovieDAO - Data Access Object for Movie operations.
 * Uses JDBC PreparedStatements to prevent SQL Injection.
 */
public class MovieDAO {

    /**
     * Retrieves all movies from the database.
     * @return List of Movie objects
     */
    public List<Movie> getAllMovies() {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT * FROM movies ORDER BY rating DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Movie movie = new Movie();
                movie.setMovieId(rs.getInt("movie_id"));
                movie.setTitle(rs.getString("title"));
                movie.setGenre(rs.getString("genre"));
                movie.setLanguage(rs.getString("language"));
                movie.setDurationMins(rs.getInt("duration_mins"));
                movie.setReleaseDate(rs.getString("release_date"));
                movie.setRating(rs.getDouble("rating"));
                movie.setPosterUrl(rs.getString("poster_url"));
                movie.setDescription(rs.getString("description"));
                movies.add(movie);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching movies: " + e.getMessage());
        }
        return movies;
    }

    /**
     * Retrieves a single movie by its ID.
     * @param movieId The ID of the movie to fetch
     * @return Movie object or null if not found
     */
    public Movie getMovieById(int movieId) {
        String sql = "SELECT * FROM movies WHERE movie_id = ?";
        Movie movie = null;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, movieId);  // Parameterized — prevents SQL injection

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    movie = new Movie();
                    movie.setMovieId(rs.getInt("movie_id"));
                    movie.setTitle(rs.getString("title"));
                    movie.setGenre(rs.getString("genre"));
                    movie.setLanguage(rs.getString("language"));
                    movie.setDurationMins(rs.getInt("duration_mins"));
                    movie.setRating(rs.getDouble("rating"));
                    movie.setDescription(rs.getString("description"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error fetching movie by ID: " + e.getMessage());
        }
        return movie;
    }

    /**
     * Retrieves movies filtered by genre.
     * @param genre Genre to filter by
     * @return List of matching Movie objects
     */
    public List<Movie> getMoviesByGenre(String genre) {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT * FROM movies WHERE genre = ? ORDER BY rating DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, genre);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Movie movie = new Movie();
                    movie.setMovieId(rs.getInt("movie_id"));
                    movie.setTitle(rs.getString("title"));
                    movie.setGenre(rs.getString("genre"));
                    movie.setRating(rs.getDouble("rating"));
                    movies.add(movie);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error fetching movies by genre: " + e.getMessage());
        }
        return movies;
    }

    /**
     * Inserts a new movie into the database. (Admin only)
     * @param movie Movie object to insert
     * @return true if insertion was successful
     */
    public boolean addMovie(Movie movie) {
        String sql = "INSERT INTO movies (title, genre, language, duration_mins, release_date, rating, poster_url, description) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, movie.getTitle());
            ps.setString(2, movie.getGenre());
            ps.setString(3, movie.getLanguage());
            ps.setInt(4, movie.getDurationMins());
            ps.setString(5, movie.getReleaseDate());
            ps.setDouble(6, movie.getRating());
            ps.setString(7, movie.getPosterUrl());
            ps.setString(8, movie.getDescription());

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("Error adding movie: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a movie record by ID.
     * @param movieId Movie ID to delete
     * @return true if deletion was successful
     */
    public boolean deleteMovie(int movieId) {
        String sql = "DELETE FROM movies WHERE movie_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, movieId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting movie: " + e.getMessage());
            return false;
        }
    }
}
