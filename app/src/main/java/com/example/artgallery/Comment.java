package com.example.artgallery;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "comments")
public class Comment {

    @PrimaryKey(autoGenerate = true)
    public int id;
    public int userId;
    public int artworkId;
    public String authorName;
    public String text;
    public long dateMillis;

    public Comment(int userId, int artworkId, String authorName, String text) {
        this.userId = userId;
        this.artworkId = artworkId;
        this.authorName = authorName;
        this.text = text;
        this.dateMillis = System.currentTimeMillis();
    }
}