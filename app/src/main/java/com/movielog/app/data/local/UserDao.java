package com.movielog.app.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.movielog.app.data.model.User;
import java.util.List;

@Dao
public interface UserDao {

    @Insert
    long insert(User user);

    @Query("SELECT * FROM users WHERE email = :email AND password = :password")
    User login(String email, String password);

    @Query("SELECT * FROM users WHERE email = :email")
    User getUserByEmail(String email);

    // ADD THIS METHOD: This is what the Repository is looking for!
    @Query("SELECT * FROM users WHERE username = :username")
    User getUserByUsername(String username);

    @Query("SELECT * FROM users WHERE id = :id")
    User getUserById(int id);

    @Query("SELECT * FROM users")
    List<User> getAllUsers();

    @Query("UPDATE users SET password = :newPassword WHERE email = :email")
    void updatePassword(String email, String newPassword);

    @Query("DELETE FROM users WHERE id = :id")
    void deleteById(int id);
}

