package com.movielog.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.movielog.app.data.model.ListMovieCrossRef;
import com.movielog.app.data.model.Movie;
import com.movielog.app.data.model.UserList;

import java.util.List;

@Dao
public interface UserListDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertMovie(Movie movie);

    @Insert
    void createList(UserList list);

    // NEW: The ability to delete a playlist
    @Delete
    void deleteList(UserList list);

    @Query("SELECT * FROM user_lists WHERE userId = :userId")
    LiveData<List<UserList>> getUserLists(int userId);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void addMovieToList(ListMovieCrossRef crossRef);

    @Query("SELECT movies.* FROM movies " +
            "INNER JOIN list_movie_cross_ref ON movies.id = list_movie_cross_ref.movieId " +
            "WHERE list_movie_cross_ref.listId = :listId")
    LiveData<List<Movie>> getMoviesInList(int listId);

    // NEW: Unlink a specific movie from a specific list
    @Query("DELETE FROM list_movie_cross_ref WHERE listId = :listId AND movieId = :movieId")
    void removeMovieFromList(int listId, String movieId);
}