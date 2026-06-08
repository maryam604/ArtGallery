package com.example.artgallery;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "artworks")
public class Artwork {

    @PrimaryKey(autoGenerate = true)
    public int id;
    public int artistId;
    public String artistName;
    public String title;
    public String description;
    public String imageUri;
    public String category;
    public String tags;
    public long uploadDateMillis;
    public int likeCount;

    public Artwork(int artistId, String artistName, String title,
                   String description, String imageUri,
                   String category, String tags) {
        this.artistId = artistId;
        this.artistName = artistName;
        this.title = title;
        this.description = description;
        this.imageUri = imageUri;
        this.category = category;
        this.tags = tags;
        this.uploadDateMillis = System.currentTimeMillis();
        this.likeCount = 0;
    }
}