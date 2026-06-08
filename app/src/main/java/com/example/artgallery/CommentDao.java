package com.example.artgallery;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface CommentDao {

    @Insert
    void insert(Comment comment);

    @Query("SELECT * FROM comments WHERE artworkId = :artworkId ORDER BY dateMillis ASC")
    LiveData<List<Comment>> getCommentsForArtwork(int artworkId);
}