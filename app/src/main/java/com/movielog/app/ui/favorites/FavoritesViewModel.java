package com.movielog.app.ui.favorites;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.movielog.app.data.model.FavoriteMovie;
import com.movielog.app.data.model.UserList;
import com.movielog.app.data.repository.FavoriteRepository;
import com.movielog.app.data.repository.UserListRepository;

import java.util.List;

public class FavoritesViewModel extends AndroidViewModel {

    private final FavoriteRepository favoriteRepository;
    private final UserListRepository userListRepository;
    private final LiveData<List<FavoriteMovie>> allFavorites;

    public FavoritesViewModel(@NonNull Application application) {
        super(application);
        favoriteRepository = new FavoriteRepository(application);
        userListRepository = new UserListRepository(application);

        // UPDATED: Get the logged-in user's ID to fetch ONLY their movies
        SharedPreferences prefs = application.getSharedPreferences("movielog_prefs", Context.MODE_PRIVATE);
        int currentUserId = prefs.getInt("user_id", -1);

        allFavorites = favoriteRepository.getAllFavorites(currentUserId);
    }

    public LiveData<List<FavoriteMovie>> getAllFavorites() {
        return allFavorites;
    }

    public void insert(FavoriteMovie movie) {
        favoriteRepository.insert(movie);
    }

    public void delete(FavoriteMovie movie) {
        favoriteRepository.delete(movie);
    }

    public LiveData<List<UserList>> getUserLists(int userId) {
        return userListRepository.getUserLists(userId);
    }

    public void createNewList(String name, int userId) {
        userListRepository.createList(name, userId);
    }

    public void deleteList(UserList list) {
        userListRepository.deleteList(list);
    }
}