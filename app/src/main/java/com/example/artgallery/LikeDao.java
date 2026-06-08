package com.example.artgallery;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

@Dao
public interface LikeDao {

    @Insert
    void insert(Like like);

    @Delete
    void delete(Like like);

    @Query("SELECT * FROM likes WHERE userId = :userId AND artworkId = :artworkId LIMIT 1")
    Like findLike(int userId, int artworkId);
}