package com.example.artgallery;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "likes")
public class Like {

    @PrimaryKey(autoGenerate = true)
    public int id;
    public int userId;
    public int artworkId;

    public Like(int userId, int artworkId) {
        this.userId = userId;
        this.artworkId = artworkId;
    }
}