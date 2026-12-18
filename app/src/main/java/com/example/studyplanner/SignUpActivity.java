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

public class SignUpActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilPassword;
    private TextInputEditText etName, etEmail, etPassword;
    private Button btnSignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        SystemBars.apply(this, true);

        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnSignUp = findViewById(R.id.btnSignUp);
        TextView tvLoginLink = findViewById(R.id.tvLoginLink);

        btnSignUp.setOnClickListener(v -> {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

            boolean valid = true;
            if (TextUtils.isEmpty(name)) {
                tilName.setError("Enter your full name");
                valid = false;
            } else {
                tilName.setError(null);
            }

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
                        .putString("user_name", name)
                        .apply();

                Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                intent.putExtra("userName", name);
                startActivity(intent);
                finishAffinity();
            }
        });

        tvLoginLink.setOnClickListener(v -> finish());
    }
}
