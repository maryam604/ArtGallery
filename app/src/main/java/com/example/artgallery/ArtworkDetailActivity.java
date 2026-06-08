package com.example.artgallery;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ArtworkDetailActivity extends AppCompatActivity {

    private AppDatabase db;
    private SessionManager sessionManager;
    private Artwork currentArtwork;
    private int artworkId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_artwork_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db             = AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);
        artworkId      = getIntent().getIntExtra("artworkId", -1);
        int userId     = sessionManager.getUserId();

        ImageView ivImage          = findViewById(R.id.ivDetailImage);
        TextView tvTitle           = findViewById(R.id.tvDetailTitle);
        TextView tvCategory        = findViewById(R.id.tvDetailCategory);
        TextView tvArtist          = findViewById(R.id.tvDetailArtist);
        TextView tvDate            = findViewById(R.id.tvDetailDate);
        TextView tvDescription     = findViewById(R.id.tvDetailDescription);
        TextView tvTags            = findViewById(R.id.tvDetailTags);
        TextView tvLikeCount       = findViewById(R.id.tvDetailLikeCount);
        Button btnLike             = findViewById(R.id.btnDetailLike);
        Button btnEdit             = findViewById(R.id.btnEditArt);
        TextInputEditText etComment = findViewById(R.id.etComment);
        Button btnPostComment      = findViewById(R.id.btnPostComment);

        // Comments RecyclerView
        CommentAdapter commentAdapter = new CommentAdapter();
        RecyclerView rvComments = findViewById(R.id.recyclerComments);
        rvComments.setLayoutManager(new LinearLayoutManager(this));
        rvComments.setAdapter(commentAdapter);

        db.commentDao().getCommentsForArtwork(artworkId)
                .observe(this, commentAdapter::submitList);

        // Load artwork
        AppDatabase.executor.execute(() -> {
            currentArtwork = db.artworkDao().findById(artworkId);
            runOnUiThread(() -> {
                if (currentArtwork == null) { finish(); return; }

                if (getSupportActionBar() != null)
                    getSupportActionBar().setTitle(currentArtwork.title);

                Glide.with(this)
                        .load(currentArtwork.imageUri)
                        .centerCrop()
                        .into(ivImage);

                tvTitle.setText(currentArtwork.title);
                tvCategory.setText(currentArtwork.category);
                tvArtist.setText("by " + currentArtwork.artistName);
                tvDate.setText(new SimpleDateFormat("MMMM d, yyyy",
                        Locale.getDefault())
                        .format(new Date(currentArtwork.uploadDateMillis)));
                tvDescription.setText(currentArtwork.description);
                tvTags.setText(currentArtwork.tags.isEmpty()
                        ? "" : "#" + currentArtwork.tags.replace(",", " #"));
                tvLikeCount.setText(currentArtwork.likeCount + " likes");

                // Artist click → profile
                tvArtist.setOnClickListener(v -> {
                    Intent i = new Intent(this, ArtistProfileActivity.class);
                    i.putExtra("artistId", currentArtwork.artistId);
                    startActivity(i);
                });

                // Edit button for owner
                if (currentArtwork.artistId == userId) {
                    btnEdit.setVisibility(View.VISIBLE);
                    btnEdit.setOnClickListener(v -> {
                        Intent i = new Intent(this, UploadArtworkActivity.class);
                        i.putExtra("artworkId", currentArtwork.id);
                        startActivity(i);
                    });
                }

                // Like button
                AppDatabase.executor.execute(() -> {
                    Like existing = db.likeDao().findLike(userId, artworkId);
                    runOnUiThread(() -> {
                        if (existing != null) {
                            btnLike.setText("♥ Liked");
                        }
                    });
                });

                btnLike.setOnClickListener(v -> toggleLike(btnLike, tvLikeCount));
            });
        });

        // Post comment
        btnPostComment.setOnClickListener(v -> {
            String text = etComment.getText().toString().trim();
            if (text.isEmpty()) {
                etComment.setError("Write something first");
                return;
            }
            String authorName = sessionManager.getUserName();
            Comment comment = new Comment(userId, artworkId, authorName, text);
            AppDatabase.executor.execute(() -> {
                db.commentDao().insert(comment);
                runOnUiThread(() -> {
                    etComment.setText("");
                    Toast.makeText(this, "Comment posted!", Toast.LENGTH_SHORT).show();
                });
            });
        });
    }

    private void toggleLike(Button btnLike, TextView tvLikeCount) {
        int userId = sessionManager.getUserId();
        AppDatabase.executor.execute(() -> {
            Like existing = db.likeDao().findLike(userId, artworkId);
            if (existing != null) {
                db.likeDao().delete(existing);
                db.artworkDao().decrementLike(artworkId);
                currentArtwork.likeCount--;
            } else {
                db.likeDao().insert(new Like(userId, artworkId));
                db.artworkDao().incrementLike(artworkId);
                currentArtwork.likeCount++;
            }
            runOnUiThread(() -> {
                btnLike.setText(existing != null ? "♥ Like" : "♥ Liked");
                tvLikeCount.setText(currentArtwork.likeCount + " likes");
            });
        });
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}