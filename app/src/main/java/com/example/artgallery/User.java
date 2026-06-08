package com.example.artgallery;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {

    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public String email;
    public String passwordHash;
    public String bio;
    public String avatarUri;

    public User(String name, String email, String passwordHash) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.bio = "";
        this.avatarUri = "";
    }
}