package com.example.artgallery;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MyLikesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_likes);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        AppDatabase db = AppDatabase.getInstance(this);
        SessionManager sessionManager = new SessionManager(this);
        int userId = sessionManager.getUserId();

        ArtworkAdapter adapter = new ArtworkAdapter(
                new ArtworkAdapter.OnArtworkListener() {
                    @Override
                    public void onClick(Artwork artwork) {
                        Intent i = new Intent(MyLikesActivity.this,
                                ArtworkDetailActivity.class);
                        i.putExtra("artworkId", artwork.id);
                        startActivity(i);
                    }
                    @Override
                    public void onLike(Artwork artwork) {
                        Toast.makeText(MyLikesActivity.this,
                                "Open artwork to unlike", Toast.LENGTH_SHORT).show();
                    }
                });

        RecyclerView rv = findViewById(R.id.recyclerLikes);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        rv.setAdapter(adapter);

        db.artworkDao().getLikedArtworks(userId)
                .observe(this, adapter::submitList);
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}