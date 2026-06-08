package com.example.artgallery;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private SessionManager sessionManager;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, GalleryActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        etEmail    = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin    = findViewById(R.id.btnLogin);
        TextView tvRegister = findViewById(R.id.tvRegister);
        db = AppDatabase.getInstance(this);

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty())    { etEmail.setError("Required"); return; }
        if (password.isEmpty()) { etPassword.setError("Required"); return; }

        String hash = PasswordUtils.hash(password);
        AppDatabase.executor.execute(() -> {
            User user = db.userDao().login(email, hash);
            runOnUiThread(() -> {
                if (user != null) {
                    sessionManager.saveSession(user.id, user.name, user.email);
                    Toast.makeText(this,
                            "Welcome back, " + user.name + "!", Toast.LENGTH_SHORT).show();
                    Intent i = new Intent(this, GalleryActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finish();
                } else {
                    Toast.makeText(this,
                            "Invalid email or password", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}