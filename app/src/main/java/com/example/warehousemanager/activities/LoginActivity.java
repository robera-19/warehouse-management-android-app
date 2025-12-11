package com.example.warehousemanager.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.warehousemanager.R;
import com.example.warehousemanager.utils.SessionManager;
import java.util.HashMap;

public class LoginActivity extends AppCompatActivity {
    EditText etUsername, etPassword;
    Button btnLogin;
    TextView tvGoSignup;
    SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        session = new SessionManager(getApplicationContext());
        if(session.isLoggedIn()){
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        etUsername = findViewById(R.id.et_login_username);
        etPassword = findViewById(R.id.et_login_password);
        btnLogin = findViewById(R.id.btn_login);
        tvGoSignup = findViewById(R.id.tv_go_signup);

        btnLogin.setOnClickListener(v -> {
            String inputName = etUsername.getText().toString().trim();
            String inputPass = etPassword.getText().toString().trim();

            if(inputName.isEmpty() || inputPass.isEmpty()) {
                Toast.makeText(this, "Enter Username and Password", Toast.LENGTH_SHORT).show();
                return;
            }

            HashMap<String, String> user = session.getUserDetails();
            String savedName = user.get(SessionManager.KEY_NAME);
            String savedPass = user.get(SessionManager.KEY_PASSWORD);

            if (savedName == null) {
                Toast.makeText(this, "No account. Sign up first.", Toast.LENGTH_LONG).show();
            } else if (savedName.equalsIgnoreCase(inputName) && savedPass.equals(inputPass)) {
                session.setLoginState(true);
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Wrong Credentials", Toast.LENGTH_SHORT).show();
            }
        });

        tvGoSignup.setOnClickListener(v -> {
            startActivity(new Intent(this, SignUpActivity.class));
        });
    }
}