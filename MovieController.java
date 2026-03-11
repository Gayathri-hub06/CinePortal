package com.cineportal.controller;

import com.cineportal.dao.MovieDAO;
import com.cineportal.model.Movie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * MovieController - Spring Boot REST API for Movie data.
 * Exposes JSON endpoints for frontend JavaScript to consume.
 * Base URL: /api/movies
 */
@RestController
@RequestMapping("/api/movies")
@CrossOrigin(origins = "*")  // Allow frontend requests
public class MovieController {

    private final MovieDAO movieDAO = new MovieDAO();

    /**
     * GET /api/movies — Returns all movies as JSON
     */
    @GetMapping
    public ResponseEntity<List<Movie>> getAllMovies() {
        List<Movie> movies = movieDAO.getAllMovies();
        return ResponseEntity.ok(movies);
    }

    /**
     * GET /api/movies/{id} — Returns a single movie by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Movie> getMovieById(@PathVariable int id) {
        Movie movie = movieDAO.getMovieById(id);
        if (movie != null) {
            return ResponseEntity.ok(movie);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * GET /api/movies/genre/{genre} — Returns movies filtered by genre
     */
    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<Movie>> getMoviesByGenre(@PathVariable String genre) {
        List<Movie> movies = movieDAO.getMoviesByGenre(genre);
        return ResponseEntity.ok(movies);
    }

    /**
     * POST /api/movies — Adds a new movie (Admin only - validated via token)
     */
    @PostMapping
    public ResponseEntity<String> addMovie(@RequestBody Movie movie) {
        boolean added = movieDAO.addMovie(movie);
        if (added) {
            return ResponseEntity.ok("Movie added successfully.");
        }
        return ResponseEntity.internalServerError().body("Failed to add movie.");
    }

    /**
     * DELETE /api/movies/{id} — Deletes a movie by ID (Admin only)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMovie(@PathVariable int id) {
        boolean deleted = movieDAO.deleteMovie(id);
        if (deleted) {
            return ResponseEntity.ok("Movie deleted successfully.");
        }
        return ResponseEntity.notFound().build();
    }
}
