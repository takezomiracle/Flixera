package com.movielog.app.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.movielog.app.data.local.AppDatabase;
import com.movielog.app.data.local.UserListDao;
import com.movielog.app.data.model.ListMovieCrossRef;
import com.movielog.app.data.model.Movie;
import com.movielog.app.data.model.UserList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserListRepository {
    private final UserListDao userListDao;
    private final ExecutorService executorService;

    public UserListRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        userListDao = db.userListDao();
        executorService = Executors.newSingleThreadExecutor();
    }

    public void createList(String name, int userId) {
        executorService.execute(() -> userListDao.createList(new UserList(name, userId)));
    }

    public void addMovieToList(int listId, Movie movie) {
        executorService.execute(() -> {
            userListDao.insertMovie(movie);
            userListDao.addMovieToList(new ListMovieCrossRef(listId, movie.getImdbId()));
        });
    }

    public LiveData<List<UserList>> getUserLists(int userId) {
        return userListDao.getUserLists(userId);
    }

    // FIXED: Added this missing method to connect the ViewModel to the DAO
    public LiveData<List<Movie>> getMoviesInList(int listId) {
        return userListDao.getMoviesInList(listId);
    }

    // In Repository
    public void deleteList(UserList list) {
        executorService.execute(() -> userListDao.deleteList(list));
    }

    // Add this to your UserListRepository class
    public void removeMovieFromList(int listId, String movieId) {
        executorService.execute(() -> userListDao.removeMovieFromList(listId, movieId));
    }
}