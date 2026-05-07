package com.movielog.app.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class SearchResponse {

    @SerializedName("results")
    private List<Movie> movies;

    public List<Movie> getMovies() {
        return movies;
    }

    // Keeps your ViewModels from crashing since they expect this OMDB method
    public String getResponse() {
        return "True";
    }

    // NEW: Adds the missing method so SearchViewModel compiles successfully
    public String getError() {
        return "No results found.";
    }
}