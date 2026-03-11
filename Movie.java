package com.cineportal.model;

/**
 * Movie Model - Represents a movie entity in the Cinema Portal.
 */
public class Movie {

    private int movieId;
    private String title;
    private String genre;
    private String language;
    private int durationMins;
    private String releaseDate;
    private double rating;
    private String posterUrl;
    private String description;

    // Default Constructor
    public Movie() {}

    // Parameterized Constructor
    public Movie(int movieId, String title, String genre, String language,
                 int durationMins, String releaseDate, double rating, String posterUrl) {
        this.movieId = movieId;
        this.title = title;
        this.genre = genre;
        this.language = language;
        this.durationMins = durationMins;
        this.releaseDate = releaseDate;
        this.rating = rating;
        this.posterUrl = posterUrl;
    }

    // Getters and Setters
    public int getMovieId() { return movieId; }
    public void setMovieId(int movieId) { this.movieId = movieId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public int getDurationMins() { return durationMins; }
    public void setDurationMins(int durationMins) { this.durationMins = durationMins; }

    public String getReleaseDate() { return releaseDate; }
    public void setReleaseDate(String releaseDate) { this.releaseDate = releaseDate; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return "Movie{id=" + movieId + ", title='" + title + "', genre='" + genre + "', rating=" + rating + "}";
    }
}
