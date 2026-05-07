package com.movielog.app.data.model;

import com.google.gson.annotations.SerializedName;

public class MovieDetail {

    @SerializedName("id")
    private String imdbId;

    @SerializedName("title")
    private String title;

    @SerializedName("release_date")
    private String year;

    @SerializedName("poster_path")
    private String poster;

    @SerializedName("overview")
    private String plot;

    @SerializedName("vote_average")
    private String imdbRating;

    // TMDB handles genres/actors differently, so we use fallbacks to keep UI safe
    private String genre = "Movie";
    private String director = "See Cast & Crew";
    private String actors = "See Cast & Crew";

    public String getImdbId() { return imdbId; }
    public String getTitle() { return title; }
    public String getPlot() { return plot; }
    public String getImdbRating() { return imdbRating; }
    public String getGenre() { return genre; }
    public String getDirector() { return director; }
    public String getActors() { return actors; }

    public String getYear() {
        if (year != null && year.length() >= 4) return year.substring(0, 4);
        return year;
    }

    public String getPoster() {
        if (poster != null && !poster.startsWith("http")) {
            return "https://image.tmdb.org/t/p/w500" + poster;
        }
        return poster;
    }
}