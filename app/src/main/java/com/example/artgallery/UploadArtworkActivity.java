package com.example.artgallery;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;

public class UploadArtworkActivity extends AppCompatActivity {

    private TextInputEditText etTitle, etDescription, etTags;
    private Spinner spinnerCategory;
    private ImageView ivPreview;
    private String selectedImageUri = "";
    private AppDatabase db;
    private SessionManager sessionManager;
    private Artwork existingArtwork = null;
    private int artworkId = -1;

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) {
                            try {
                                getContentResolver().takePersistableUriPermission(
                                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            } catch (Exception e) {
                                // permission not needed for all URIs
                            }
                            selectedImageUri = uri.toString();
                            Glide.with(this)
                                    .load(uri)
                                    .centerCrop()
                                    .into(ivPreview);
                        }
                    });

    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        if (granted) {
                            imagePicker.launch("image/*");
                        } else {
                            Toast.makeText(this,
                                    "Permission needed to pick images",
                                    Toast.LENGTH_LONG).show();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_artwork);

        db             = AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);

        etTitle         = findViewById(R.id.etArtTitle);
        etDescription   = findViewById(R.id.etArtDescription);
        etTags          = findViewById(R.id.etArtTags);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        ivPreview       = findViewById(R.id.ivPreview);
        Button btnPickImage = findViewById(R.id.btnPickImage);
        Button btnSave      = findViewById(R.id.btnSaveArtwork);
        Button btnDelete    = findViewById(R.id.btnDeleteArtwork);
        TextView tvTitle    = findViewById(R.id.tvUploadTitle);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.art_categories,
                android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        artworkId = getIntent().getIntExtra("artworkId", -1);
        if (artworkId != -1) {
            tvTitle.setText("Edit Artwork");
            btnDelete.setVisibility(android.view.View.VISIBLE);
            loadExisting();
        }

        btnPickImage.setOnClickListener(v -> checkPermissionAndPick());
        btnSave.setOnClickListener(v -> saveArtwork());
        btnDelete.setOnClickListener(v -> deleteArtwork());
    }

    private void checkPermissionAndPick() {
        String permission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_IMAGES;
        } else {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        }

        if (ContextCompat.checkSelfPermission(this, permission)
                == PackageManager.PERMISSION_GRANTED) {
            imagePicker.launch("image/*");
        } else {
            permissionLauncher.launch(permission);
        }
    }

    private void loadExisting() {
        AppDatabase.executor.execute(() -> {
            existingArtwork = db.artworkDao().findById(artworkId);
            runOnUiThread(() -> {
                if (existingArtwork == null) { finish(); return; }
                etTitle.setText(existingArtwork.title);
                etDescription.setText(existingArtwork.description);
                etTags.setText(existingArtwork.tags);
                selectedImageUri = existingArtwork.imageUri;
                Glide.with(this).load(existingArtwork.imageUri)
                        .centerCrop().into(ivPreview);
                ArrayAdapter a = (ArrayAdapter) spinnerCategory.getAdapter();
                int pos = a.getPosition(existingArtwork.category);
                if (pos >= 0) spinnerCategory.setSelection(pos);
            });
        });
    }

    private void saveArtwork() {
        String title    = etTitle.getText().toString().trim();
        String desc     = etDescription.getText().toString().trim();
        String tags     = etTags.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (title.isEmpty()) { etTitle.setError("Required"); return; }
        if (desc.isEmpty())  { etDescription.setError("Required"); return; }
        if (selectedImageUri.isEmpty()) {
            Toast.makeText(this, "Please choose an image",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int userId   = sessionManager.getUserId();
        String uName = sessionManager.getUserName();

        AppDatabase.executor.execute(() -> {
            if (existingArtwork != null) {
                existingArtwork.title       = title;
                existingArtwork.description = desc;
                existingArtwork.tags        = tags;
                existingArtwork.category    = category;
                existingArtwork.imageUri    = selectedImageUri;
                db.artworkDao().update(existingArtwork);
            } else {
                Artwork art = new Artwork(
                        userId, uName, title, desc,
                        selectedImageUri, category, tags);
                db.artworkDao().insert(art);
            }
            runOnUiThread(() -> {
                Toast.makeText(this,
                        existingArtwork != null
                                ? "Artwork updated!" : "Artwork uploaded!",
                        Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    private void deleteArtwork() {
        if (existingArtwork == null) return;
        AppDatabase.executor.execute(() -> {
            db.artworkDao().delete(existingArtwork);
            runOnUiThread(() -> {
                Toast.makeText(this, "Artwork deleted",
                        Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}