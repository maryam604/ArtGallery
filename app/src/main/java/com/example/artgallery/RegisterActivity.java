package com.example.artgallery;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPassword, etConfirmPassword;
    private AppDatabase db;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etName            = findViewById(R.id.etName);
        etEmail           = findViewById(R.id.etEmail);
        etPassword        = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvLogin   = findViewById(R.id.tvLogin);

        db             = AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);

        btnRegister.setOnClickListener(v -> attemptRegister());
        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void attemptRegister() {
        String name     = etName.getText().toString().trim();
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm  = etConfirmPassword.getText().toString().trim();

        if (name.isEmpty()) { etName.setError("Required"); return; }
        if (email.isEmpty() ||
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email"); return;
        }
        if (password.length() < 6) {
            etPassword.setError("At least 6 characters"); return;
        }
        if (!password.equals(confirm)) {
            etConfirmPassword.setError("Passwords do not match"); return;
        }

        String hash = PasswordUtils.hash(password);
        AppDatabase.executor.execute(() -> {
            User existing = db.userDao().findByEmail(email);
            runOnUiThread(() -> {
                if (existing != null) {
                    etEmail.setError("Email already registered");
                } else {
                    AppDatabase.executor.execute(() -> {
                        User newUser = new User(name, email, hash);
                        long userId  = db.userDao().insert(newUser);
                        runOnUiThread(() -> {
                            sessionManager.saveSession((int) userId, name, email);
                            Toast.makeText(this,
                                    "Welcome, " + name + "!", Toast.LENGTH_SHORT).show();
                            Intent i = new Intent(this, GalleryActivity.class);
                            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(i);
                            finish();
                        });
                    });
                }
            });
        });
    }
}