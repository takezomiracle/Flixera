package com.movielog.app.data.model;

import androidx.room.Entity;
import androidx.annotation.NonNull;

// UPDATED: Composite primary key ties a specific movie to a specific user
@Entity(tableName = "favorites", primaryKeys = {"imdbId", "userId"})
public class FavoriteMovie {

    @NonNull
    private String imdbId;

    @NonNull
    private Integer userId; // NEW: The magic column that isolates accounts!

    private String title;
    private String year;
    private String poster;
    private String genre;
    private String imdbRating;

    // Constructor updated to require userId
    public FavoriteMovie(@NonNull String imdbId, @NonNull Integer userId, String title,
                         String year, String poster,
                         String genre, String imdbRating) {
        this.imdbId = imdbId;
        this.userId = userId;
        this.title = title;
        this.year = year;
        this.poster = poster;
        this.genre = genre;
        this.imdbRating = imdbRating;
    }

    // Getters and Setters
    @NonNull
    public String getImdbId() { return imdbId; }
    public void setImdbId(@NonNull String imdbId) { this.imdbId = imdbId; }

    @NonNull
    public Integer getUserId() { return userId; }
    public void setUserId(@NonNull Integer userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public String getPoster() { return poster; }
    public void setPoster(String poster) { this.poster = poster; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getImdbRating() { return imdbRating; }
    public void setImdbRating(String imdbRating) { this.imdbRating = imdbRating; }
}