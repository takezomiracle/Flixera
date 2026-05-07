package com.movielog.app.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;

@Entity(tableName = "movies") // Added this
public class Movie {

    @PrimaryKey // Added this
    @NonNull
    @SerializedName("id")
    private String id; // Renamed to 'id' for cleaner SQL

    @SerializedName("title")
    private String title;

    @SerializedName("release_date")
    private String year;

    @SerializedName("poster_path")
    private String poster;

    private String type = "movie";

    public Movie() {}

    // We keep this name so your Fragments/Adapters don't break
    public String getImdbId() { return id; }
    public void setImdbId(String imdbId) { this.id = imdbId; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getYear() {
        if (year != null && year.length() >= 4) return year.substring(0, 4);
        return year;
    }
    public void setYear(String year) { this.year = year; }

    public String getPoster() {
        if (poster != null && !poster.startsWith("http")) {
            return "https://image.tmdb.org/t/p/w500" + poster;
        }
        return poster;
    }
    public void setPoster(String poster) { this.poster = poster; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}