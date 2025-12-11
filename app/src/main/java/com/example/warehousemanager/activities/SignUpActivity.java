package com.example.warehousemanager.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.warehousemanager.R;
import com.example.warehousemanager.utils.SessionManager;

public class SignUpActivity extends AppCompatActivity {
    ImageView imgProfile;
    EditText etUsername, etPassword, etConfirm;
    Button btnSignup;
    TextView tvGoLogin;
    SessionManager session;
    Uri selectedImageUri = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        session = new SessionManager(getApplicationContext());
        imgProfile = findViewById(R.id.img_profile_signup);
        etUsername = findViewById(R.id.et_signup_username);
        etPassword = findViewById(R.id.et_signup_password);
        etConfirm = findViewById(R.id.et_signup_confirm_password);
        btnSignup = findViewById(R.id.btn_signup);
        tvGoLogin = findViewById(R.id.tv_go_login);

        ActivityResultLauncher<String> imagePicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        Glide.with(this).load(uri).circleCrop().into(imgProfile);
                    }
                }
        );
        imgProfile.setOnClickListener(v -> imagePicker.launch("image/*"));

        btnSignup.setOnClickListener(v -> {
            String name = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();
            String conf = etConfirm.getText().toString().trim();

            if (name.isEmpty() || pass.isEmpty() || conf.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            } else if (!pass.equals(conf)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            } else {
                String img = (selectedImageUri != null) ? selectedImageUri.toString() : "";
                session.createLoginSession(name, pass, img);
                Toast.makeText(this, "Created!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, MainActivity.class));
                finishAffinity();
            }
        });

        tvGoLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}