package com.example.artgallery;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import java.util.List;

public class GalleryActivity extends AppCompatActivity {

    private AppDatabase db;
    private SessionManager sessionManager;
    private ArtworkAdapter adapter;
    private String currentCategory = "All";
    private LiveData<List<Artwork>> currentLiveData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        db             = AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);

        adapter = new ArtworkAdapter(new ArtworkAdapter.OnArtworkListener() {
            @Override
            public void onClick(Artwork artwork) {
                Intent i = new Intent(GalleryActivity.this,
                        ArtworkDetailActivity.class);
                i.putExtra("artworkId", artwork.id);
                startActivity(i);
            }
            @Override
            public void onLike(Artwork artwork) {
                toggleLike(artwork);
            }
        });

        RecyclerView rv = findViewById(R.id.recyclerGallery);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        rv.setAdapter(adapter);

        loadArtworks("All", null);

        // Search
        TextInputEditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int i, int i1, int i2) {}
            @Override public void onTextChanged(CharSequence s, int i, int i1, int i2) {
                String q = s.toString().trim();
                loadArtworks(q.isEmpty() ? currentCategory : null, q.isEmpty() ? null : q);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Category chips
        ChipGroup chipGroup = findViewById(R.id.chipGroup);
        chipGroup.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.isEmpty()) return;
            int id = ids.get(0);
            if      (id == R.id.chipAll)          currentCategory = "All";
            else if (id == R.id.chipPainting)     currentCategory = "Painting";
            else if (id == R.id.chipIllustration) currentCategory = "Illustration";
            else if (id == R.id.chipPhotography)  currentCategory = "Photography";
            else if (id == R.id.chipAbstract)     currentCategory = "Abstract";
            else if (id == R.id.chipSketch)       currentCategory = "Sketch";
            else if (id == R.id.chipOther)        currentCategory = "Other";
            loadArtworks(currentCategory, null);
        });

        // Upload
        findViewById(R.id.btnUpload).setOnClickListener(v ->
                startActivity(new Intent(this, UploadArtworkActivity.class)));

        // My Likes
        findViewById(R.id.tvMyLikes).setOnClickListener(v ->
                startActivity(new Intent(this, MyLikesActivity.class)));

        // Profile
        findViewById(R.id.tvProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ArtistProfileActivity.class)));

        // Logout
        findViewById(R.id.tvLogout).setOnClickListener(v -> {
            sessionManager.clearSession();
            Intent i = new Intent(this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });
    }

    private void loadArtworks(String category, String query) {
        if (currentLiveData != null) currentLiveData.removeObservers(this);

        if (query != null && !query.isEmpty()) {
            currentLiveData = db.artworkDao().search(query);
        } else if ("All".equals(category) || category == null) {
            currentLiveData = db.artworkDao().getAllArtworks();
        } else {
            currentLiveData = db.artworkDao().getByCategory(category);
        }
        currentLiveData.observe(this, adapter::submitList);
    }

    private void toggleLike(Artwork artwork) {
        int userId = sessionManager.getUserId();
        AppDatabase.executor.execute(() -> {
            Like existing = db.likeDao().findLike(userId, artwork.id);
            if (existing != null) {
                db.likeDao().delete(existing);
                db.artworkDao().decrementLike(artwork.id);
                runOnUiThread(() ->
                        Toast.makeText(this, "Removed from likes", Toast.LENGTH_SHORT).show());
            } else {
                db.likeDao().insert(new Like(userId, artwork.id));
                db.artworkDao().incrementLike(artwork.id);
                runOnUiThread(() ->
                        Toast.makeText(this, "Added to likes!", Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadArtworks(currentCategory, null);
    }
}