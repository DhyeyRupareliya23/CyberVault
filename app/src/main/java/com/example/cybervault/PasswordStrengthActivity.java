package com.example.cybervault;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PasswordStrengthActivity extends AppCompatActivity {

    private EditText etCheckPassword;
    private ProgressBar pbStrength;
    private TextView tvStrengthResult, tvSuggestions, tvBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_password_strength);

        etCheckPassword = findViewById(R.id.etCheckPassword);
        pbStrength = findViewById(R.id.pbStrength);
        tvStrengthResult = findViewById(R.id.tvStrengthResult);
        tvSuggestions = findViewById(R.id.tvSuggestions);
        tvBack = findViewById(R.id.tvBack);

        tvBack.setOnClickListener(v -> finish());

        etCheckPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                checkStrength(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void checkStrength(String password) {
        if (password.isEmpty()) {
            pbStrength.setProgress(0);
            tvStrengthResult.setText("Strength: -");
            tvStrengthResult.setTextColor(Color.BLACK);
            tvSuggestions.setText("Tips:\n• At least 8 characters\n• Uppercase letter (A-Z)\n• Lowercase letter (a-z)\n• Number (0-9)\n• Special symbol (@#$%!)");
            return;
        }

        int score = 0;
        StringBuilder missing = new StringBuilder();

        if (password.length() >= 8) {
            score += 20;
        } else {
            missing.append("• Add at least 8 characters\n");
        }

        if (password.matches(".*[A-Z].*")) {
            score += 20;
        } else {
            missing.append("• Add an uppercase letter (A-Z)\n");
        }

        if (password.matches(".*[a-z].*")) {
            score += 20;
        } else {
            missing.append("• Add a lowercase letter (a-z)\n");
        }

        if (password.matches(".*[0-9].*")) {
            score += 20;
        } else {
            missing.append("• Add a number (0-9)\n");
        }

        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
            score += 20;
        } else {
            missing.append("• Add a special symbol (@#$%!)\n");
        }

        pbStrength.setProgress(score);

        if (score <= 40) {
            tvStrengthResult.setText("Strength: Weak");
            tvStrengthResult.setTextColor(Color.parseColor("#DC2626"));
            pbStrength.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#DC2626")));
        } else if (score <= 80) {
            tvStrengthResult.setText("Strength: Medium");
            tvStrengthResult.setTextColor(Color.parseColor("#D97706"));
            pbStrength.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#D97706")));
        } else {
            tvStrengthResult.setText("Strength: Strong");
            tvStrengthResult.setTextColor(Color.parseColor("#16A34A"));
            pbStrength.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#16A34A")));
        }

        if (missing.length() == 0) {
            tvSuggestions.setText("Great! Your password is strong and secure.");
        } else {
            tvSuggestions.setText("Suggestions:\n" + missing.toString().trim());
        }
    }
}