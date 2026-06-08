package com.example.artgallery;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface ArtworkDao {

    @Insert
    long insert(Artwork artwork);

    @Update
    void update(Artwork artwork);

    @Delete
    void delete(Artwork artwork);

    @Query("SELECT * FROM artworks ORDER BY uploadDateMillis DESC")
    LiveData<List<Artwork>> getAllArtworks();

    @Query("SELECT * FROM artworks WHERE category = :category ORDER BY uploadDateMillis DESC")
    LiveData<List<Artwork>> getByCategory(String category);

    @Query("SELECT * FROM artworks WHERE title LIKE '%' || :q || '%' " +
            "OR tags LIKE '%' || :q || '%' OR artistName LIKE '%' || :q || '%' " +
            "ORDER BY uploadDateMillis DESC")
    LiveData<List<Artwork>> search(String q);

    @Query("SELECT * FROM artworks WHERE artistId = :artistId ORDER BY uploadDateMillis DESC")
    LiveData<List<Artwork>> getByArtist(int artistId);

    @Query("SELECT * FROM artworks WHERE id = :id LIMIT 1")
    Artwork findById(int id);

    @Query("SELECT a.* FROM artworks a INNER JOIN likes l ON a.id = l.artworkId " +
            "WHERE l.userId = :userId ORDER BY a.uploadDateMillis DESC")
    LiveData<List<Artwork>> getLikedArtworks(int userId);

    @Query("UPDATE artworks SET likeCount = likeCount + 1 WHERE id = :id")
    void incrementLike(int id);

    @Query("UPDATE artworks SET likeCount = likeCount - 1 WHERE id = :id")
    void decrementLike(int id);
}