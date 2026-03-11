package com.cineportal.servlet;

import com.cineportal.dao.MovieDAO;
import com.cineportal.model.Movie;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * MovieServlet - Handles movie listing and detail requests.
 * URL: /movies
 */
@WebServlet("/movies")
public class MovieServlet extends HttpServlet {

    private final MovieDAO movieDAO = new MovieDAO();

    /**
     * GET /movies         — Lists all movies
     * GET /movies?id=5    — Shows movie detail by ID
     * GET /movies?genre=Action — Filters by genre
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String movieIdParam = request.getParameter("id");
        String genreParam   = request.getParameter("genre");

        if (movieIdParam != null) {
            // Show single movie detail
            try {
                int movieId = Integer.parseInt(movieIdParam);
                Movie movie = movieDAO.getMovieById(movieId);

                if (movie != null) {
                    request.setAttribute("movie", movie);
                    request.getRequestDispatcher("WEB-INF/views/movie-detail.jsp").forward(request, response);
                } else {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Movie not found.");
                }
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid movie ID.");
            }

        } else if (genreParam != null && !genreParam.isEmpty()) {
            // Filter by genre
            List<Movie> movies = movieDAO.getMoviesByGenre(genreParam);
            request.setAttribute("movies", movies);
            request.setAttribute("selectedGenre", genreParam);
            request.getRequestDispatcher("WEB-INF/views/movies.jsp").forward(request, response);

        } else {
            // List all movies
            List<Movie> movies = movieDAO.getAllMovies();
            request.setAttribute("movies", movies);
            request.getRequestDispatcher("WEB-INF/views/movies.jsp").forward(request, response);
        }
    }

    /**
     * POST /movies — Admin: Add a new movie (requires ADMIN role in session)
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Security: Check admin role in session before any action
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Admin access required.");
            return;
        }

        String title       = request.getParameter("title");
        String genre       = request.getParameter("genre");
        String language    = request.getParameter("language");
        String duration    = request.getParameter("durationMins");
        String releaseDate = request.getParameter("releaseDate");
        String rating      = request.getParameter("rating");
        String posterUrl   = request.getParameter("posterUrl");
        String description = request.getParameter("description");

        Movie movie = new Movie();
        movie.setTitle(title);
        movie.setGenre(genre);
        movie.setLanguage(language);
        movie.setDurationMins(Integer.parseInt(duration));
        movie.setReleaseDate(releaseDate);
        movie.setRating(Double.parseDouble(rating));
        movie.setPosterUrl(posterUrl);
        movie.setDescription(description);

        boolean added = movieDAO.addMovie(movie);
        if (added) {
            response.sendRedirect("movies");
        } else {
            request.setAttribute("error", "Failed to add movie. Please try again.");
            request.getRequestDispatcher("WEB-INF/views/admin/add-movie.jsp").forward(request, response);
        }
    }
}
