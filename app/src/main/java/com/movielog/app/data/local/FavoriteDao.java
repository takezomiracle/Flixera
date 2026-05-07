package com.movielog.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.movielog.app.data.model.FavoriteMovie;

import java.util.List;

@Dao
public interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(FavoriteMovie movie);

    @Delete
    void delete(FavoriteMovie movie);

    // UPDATED: Only fetch favorites for the person currently logged in!
    @Query("SELECT * FROM favorites WHERE userId = :userId")
    LiveData<List<FavoriteMovie>> getAllFavorites(int userId);

    // UPDATED: Check if THIS specific user has THIS specific movie favorited
    @Query("SELECT * FROM favorites WHERE imdbId = :imdbId AND userId = :userId")
    FavoriteMovie getFavoriteById(String imdbId, int userId);

    @Query("SELECT COUNT(*) FROM favorites WHERE imdbId = :imdbId AND userId = :userId")
    int isFavorite(String imdbId, int userId);
}