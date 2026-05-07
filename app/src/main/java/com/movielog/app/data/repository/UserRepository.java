package com.movielog.app.data.repository;

import android.app.Application;
import android.util.Log;
import com.movielog.app.data.local.AppDatabase;
import com.movielog.app.data.local.UserDao;
import com.movielog.app.data.model.User;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserRepository {

    private final UserDao userDao;
    private final ExecutorService executor;

    public UserRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        userDao = db.userDao();
        executor = Executors.newSingleThreadExecutor();
    }

    // --- AUTHENTICATION METHODS ---

    public void register(User user, RegisterCallback callback) {
        executor.execute(() -> {
            try {
                if (userDao.getUserByUsername(user.getUsername()) != null) {
                    callback.onResult(false, "username_exists");
                    return;
                }
                if (userDao.getUserByEmail(user.getEmail()) != null) {
                    callback.onResult(false, "email_exists");
                    return;
                }
                userDao.insert(user);
                callback.onResult(true, "success");
            } catch (Exception e) {
                Log.e("UserRepository", "Register Error: " + e.getMessage());
                callback.onResult(false, "unexpected_error");
            }
        });
    }

    public void login(String email, String password, LoginCallback callback) {
        executor.execute(() -> {
            User user = userDao.login(email, password);
            if (user != null) {
                callback.onResult(true, user);
            } else {
                callback.onResult(false, null);
            }
        });
    }

    // --- PROFILE & SETTINGS METHODS ---

    public void getUserById(int id, UserCallback callback) {
        executor.execute(() -> {
            User user = userDao.getUserById(id);
            callback.onResult(user);
        });
    }

    public void getUserByEmail(String email, UserCallback callback) {
        executor.execute(() -> {
            User user = userDao.getUserByEmail(email);
            callback.onResult(user);
        });
    }

    public void updatePassword(String email, String newPassword, Runnable onComplete) {
        executor.execute(() -> {
            userDao.updatePassword(email, newPassword);
            if (onComplete != null) onComplete.run();
        });
    }

    // --- ADMIN METHODS (Fixes the AdminActivity Errors) ---

    public void getAllUsers(AllUsersCallback callback) {
        executor.execute(() -> {
            List<User> users = userDao.getAllUsers();
            callback.onResult(users);
        });
    }

    public void deleteUser(int userId, Runnable onComplete) {
        executor.execute(() -> {
            userDao.deleteById(userId);
            if (onComplete != null) onComplete.run();
        });
    }

    // --- CALLBACK INTERFACES (CRITICAL: Do not delete these!) ---

    public interface RegisterCallback {
        void onResult(boolean success, String errorCode);
    }

    public interface LoginCallback {
        void onResult(boolean success, User user);
    }

    public interface UserCallback {
        void onResult(User user);
    }

    public interface AllUsersCallback {
        void onResult(List<User> users);
    }
}