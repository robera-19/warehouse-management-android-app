package com.example.warehousemanager.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.warehousemanager.R;
import com.example.warehousemanager.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    // UI Components
    EditText etUsername;
    ImageView imgProfile;
    Button btnLogin;

    // Helper Variables
    SessionManager session;
    Uri selectedImageUri = null; // Stores the path of the image selected

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 1. Initialize Session Manager
        session = new SessionManager(getApplicationContext());

        // 2. Check if user is already logged in. If yes, go to Main Page.
        if (session.isLoggedIn()) {
            startActivity(new Intent(this, MainActivity.class));
            finish(); // Close this activity so user can't go back
            return;
        }

        // 3. Link UI components to XML
        etUsername = findViewById(R.id.et_username);
        imgProfile = findViewById(R.id.img_profile_register);
        btnLogin = findViewById(R.id.btn_action);

        // 4. Setup Image Picker (Standard Android Way)
        ActivityResultLauncher<String> imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        // Use Glide to load image nicely
                        Glide.with(this).load(uri).circleCrop().into(imgProfile);
                    }
                }
        );

        // 5. Image Click Listener -> Open Gallery
        imgProfile.setOnClickListener(v -> {
            imagePickerLauncher.launch("image/*");
            Toast.makeText(this, "Select Profile Picture", Toast.LENGTH_SHORT).show();
        });

        // 6. Login Button Logic
        btnLogin.setOnClickListener(v -> {
            String name = etUsername.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
            } else {
                // Convert Uri to String to save in SharedPreferences
                String imagePath = (selectedImageUri != null) ? selectedImageUri.toString() : "";

                // Save Session
                session.createLoginSession(name, imagePath);

                // Go to Dashboard
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}