package com.movielog.app.ui.profile;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.movielog.app.data.model.FavoriteMovie;
import com.movielog.app.data.model.User;
import com.movielog.app.data.repository.FavoriteRepository;
import com.movielog.app.data.repository.UserRepository;
import java.util.List;

public class ProfileViewModel extends AndroidViewModel {

    private final UserRepository userRepository;
    private final MutableLiveData<User> currentUser = new MutableLiveData<>();
    private final LiveData<List<FavoriteMovie>> favorites;

    public ProfileViewModel(Application application) {
        super(application);
        userRepository = new UserRepository(application);

        // --- UPDATED: Get the logged-in user's ID from SharedPreferences ---
        SharedPreferences prefs = application.getSharedPreferences("movielog_prefs", Context.MODE_PRIVATE);
        int currentUserId = prefs.getInt("user_id", -1);

        // --- UPDATED: Pass the userId to the repository! ---
        favorites = new FavoriteRepository(application).getAllFavorites(currentUserId);
    }

    public void loadUser(int userId) {
        userRepository.getUserById(userId, user -> currentUser.postValue(user));
    }

    public LiveData<User> getCurrentUser() { return currentUser; }
    public LiveData<List<FavoriteMovie>> getFavorites() { return favorites; }
}