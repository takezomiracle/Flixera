package com.movielog.app.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_lists")
public class UserList {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private int userId; // Ties the list to a specific user

    public UserList(String name, int userId) {
        this.name = name;
        this.userId = userId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
}