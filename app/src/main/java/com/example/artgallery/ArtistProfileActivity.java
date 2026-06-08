package com.example.artgallery;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ArtistProfileActivity extends AppCompatActivity {

    private AppDatabase db;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_artist_profile);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db             = AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);

        TextView tvAvatar    = findViewById(R.id.tvProfileAvatar);
        TextView tvName      = findViewById(R.id.tvProfileName);
        TextView tvBio       = findViewById(R.id.tvProfileBio);
        Button btnEdit       = findViewById(R.id.btnEditProfile);

        // If no artistId passed, show current user's profile
        int artistId = getIntent().getIntExtra("artistId",
                sessionManager.getUserId());
        int currentUserId = sessionManager.getUserId();

        // Show edit button only for own profile
        if (artistId == currentUserId) {
            btnEdit.setVisibility(View.VISIBLE);
            btnEdit.setOnClickListener(v ->
                    startActivity(new Intent(this, EditProfileActivity.class)));
        }

        ArtworkAdapter adapter = new ArtworkAdapter(
                new ArtworkAdapter.OnArtworkListener() {
                    @Override
                    public void onClick(Artwork artwork) {
                        Intent i = new Intent(ArtistProfileActivity.this,
                                ArtworkDetailActivity.class);
                        i.putExtra("artworkId", artwork.id);
                        startActivity(i);
                    }
                    @Override
                    public void onLike(Artwork artwork) {}
                });

        RecyclerView rv = findViewById(R.id.recyclerArtistWorks);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        db.artworkDao().getByArtist(artistId).observe(this, adapter::submitList);

        AppDatabase.executor.execute(() -> {
            User artist = db.userDao().findById(artistId);
            runOnUiThread(() -> {
                if (artist == null) return;
                if (getSupportActionBar() != null)
                    getSupportActionBar().setTitle(artist.name);
                tvName.setText(artist.name);
                tvBio.setText(artist.bio == null || artist.bio.isEmpty()
                        ? "No bio yet" : artist.bio);
                // Show first letter as avatar
                tvAvatar.setText(String.valueOf(artist.name.charAt(0)).toUpperCase());
            });
        });
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}