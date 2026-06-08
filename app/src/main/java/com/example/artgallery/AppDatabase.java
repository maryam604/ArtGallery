package com.example.artgallery;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {User.class, Artwork.class, Like.class, Comment.class},
        version = 1
)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;
    public static final ExecutorService executor = Executors.newFixedThreadPool(4);

    public abstract UserDao userDao();
    public abstract ArtworkDao artworkDao();
    public abstract LikeDao likeDao();
    public abstract CommentDao commentDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    "artgallery_db"
            ).fallbackToDestructiveMigration().build();
        }
        return instance;
    }
}