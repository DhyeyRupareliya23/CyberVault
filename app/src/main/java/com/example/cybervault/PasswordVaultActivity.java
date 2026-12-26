package com.example.cybervault;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class PasswordVaultActivity extends AppCompatActivity {

    private EditText etTitle, etUsername, etPassword;
    private Button btnSavePassword, btnBackDashboard;
    private DatabaseReference vaultRef;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_password_vault);

        mAuth = FirebaseAuth.getInstance();
        String uid = mAuth.getCurrentUser().getUid();
        vaultRef = FirebaseDatabase.getInstance().getReference("Users").child(uid).child("Passwords");

        etTitle = findViewById(R.id.etTitle);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnSavePassword = findViewById(R.id.btnSavePassword);
        btnBackDashboard = findViewById(R.id.btnBackDashboard);

        btnSavePassword.setOnClickListener(v -> savePassword());

        btnBackDashboard.setOnClickListener(v -> goToDashboard());
    }

    private void savePassword() {
        String title = etTitle.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title is required");
            return;
        }
        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Username is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            return;
        }

        String id = vaultRef.push().getKey();
        HashMap<String, Object> data = new HashMap<>();
        data.put("id", id);
        data.put("title", title);
        data.put("username", username);
        data.put("password", password);

        if (id != null) {
            vaultRef.child(id).setValue(data).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(PasswordVaultActivity.this, "Password Saved!", Toast.LENGTH_SHORT).show();
                    goToDashboard();
                } else {
                    String error = task.getException() != null ? task.getException().getMessage() : "Save failed";
                    Toast.makeText(PasswordVaultActivity.this, error, Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    private void goToDashboard() {
        Intent intent = new Intent(PasswordVaultActivity.this, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}