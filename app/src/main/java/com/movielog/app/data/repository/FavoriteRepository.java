package com.movielog.app.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.movielog.app.data.local.AppDatabase;
import com.movielog.app.data.local.FavoriteDao;
import com.movielog.app.data.model.FavoriteMovie;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FavoriteRepository {

    private FavoriteDao favoriteDao;
    private ExecutorService executor;

    public FavoriteRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        favoriteDao = db.favoriteDao();
        executor = Executors.newSingleThreadExecutor();
    }

    // UPDATED: Now requires a userId to fetch the correct user's favorites
    public LiveData<List<FavoriteMovie>> getAllFavorites(int userId) {
        return favoriteDao.getAllFavorites(userId);
    }

    // Favori ekle
    public void insert(FavoriteMovie movie) {
        executor.execute(() -> favoriteDao.insert(movie));
    }

    // Favori sil
    public void delete(FavoriteMovie movie) {
        executor.execute(() -> favoriteDao.delete(movie));
    }

    // UPDATED: Now requires a userId to check if THIS specific user favorited it
    public void isFavorite(String imdbId, int userId, FavoriteCallback callback) {
        executor.execute(() -> {
            int count = favoriteDao.isFavorite(imdbId, userId);
            callback.onResult(count > 0);
        });
    }

    // Callback interface
    public interface FavoriteCallback {
        void onResult(boolean isFavorite);
    }
}