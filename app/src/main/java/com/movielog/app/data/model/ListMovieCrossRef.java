package com.movielog.app.data.model;

import androidx.annotation.NonNull; // Added this import
import androidx.room.Entity;

@Entity(tableName = "list_movie_cross_ref",
        primaryKeys = {"listId", "movieId"})
public class ListMovieCrossRef {

    public int listId;

    @NonNull // Added this annotation
    public String movieId;

    public ListMovieCrossRef(int listId, @NonNull String movieId) {
        this.listId = listId;
        this.movieId = movieId;
    }
}