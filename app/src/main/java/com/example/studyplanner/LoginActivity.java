package com.example.studyplanner;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studyplanner.utils.SystemBars;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvSignUpLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        SystemBars.apply(this, true);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignUpLink = findViewById(R.id.tvSignUpLink);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

            boolean valid = true;
            if (TextUtils.isEmpty(email) || !email.contains("@")) {
                tilEmail.setError("Enter a valid email");
                valid = false;
            } else {
                tilEmail.setError(null);
            }

            if (TextUtils.isEmpty(password) || password.length() < 8) {
                tilPassword.setError("Password must be at least 8 characters");
                valid = false;
            } else {
                tilPassword.setError(null);
            }

            if (valid) {
                SharedPreferences prefs = getSharedPreferences("studymate_user", MODE_PRIVATE);
                prefs.edit()
                        .putBoolean("is_logged_in", true)
                        .putString("user_email", email)
                        .putString("user_name", "Alex Student")
                        .apply();

                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.putExtra("userName", "Alex Student");
                startActivity(intent);
                finish();
            }
        });

        tvSignUpLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
        });
    }
}
