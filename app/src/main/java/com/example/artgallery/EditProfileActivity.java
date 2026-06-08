package com.example.artgallery;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

public class EditProfileActivity extends AppCompatActivity {

    private TextInputEditText etName, etBio;
    private AppDatabase db;
    private SessionManager sessionManager;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        db             = AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);

        etName = findViewById(R.id.etEditName);
        etBio  = findViewById(R.id.etEditBio);
        Button btnSave = findViewById(R.id.btnSaveProfile);

        int userId = sessionManager.getUserId();
        AppDatabase.executor.execute(() -> {
            currentUser = db.userDao().findById(userId);
            runOnUiThread(() -> {
                if (currentUser == null) { finish(); return; }
                etName.setText(currentUser.name);
                etBio.setText(currentUser.bio);
            });
        });

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String bio  = etBio.getText().toString().trim();
            if (name.isEmpty()) { etName.setError("Required"); return; }

            AppDatabase.executor.execute(() -> {
                currentUser.name = name;
                currentUser.bio  = bio;
                db.userDao().update(currentUser);
                sessionManager.saveSession(
                        currentUser.id, name, currentUser.email);
                runOnUiThread(() -> {
                    Toast.makeText(this,
                            "Profile updated!", Toast.LENGTH_SHORT).show();
                    finish();
                });
            });
        });
    }
}