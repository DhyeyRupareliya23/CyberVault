package com.example.cybervault;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class DashboardActivity extends AppCompatActivity {

    private CardView cardPasswordVault, cardSecureNotes, cardFileVault, cardSavedItems, cardPasswordStrength;
    private Button btnLogout, btnDeleteAccount;
    private FirebaseAuth mAuth;
    private DatabaseReference userRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        mAuth = FirebaseAuth.getInstance();
        userRef = FirebaseDatabase.getInstance().getReference("Users");

        checkAdminDeletedNotice();

        cardPasswordVault = findViewById(R.id.cardPasswordVault);
        cardSecureNotes = findViewById(R.id.cardSecureNotes);
        cardFileVault = findViewById(R.id.cardFileVault);
        cardSavedItems = findViewById(R.id.cardSavedItems);
        cardPasswordStrength = findViewById(R.id.cardPasswordStrength);
        btnLogout = findViewById(R.id.btnLogout);
        btnDeleteAccount = findViewById(R.id.btnDeleteAccount);

        cardPasswordVault.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, PasswordVaultActivity.class)));

        cardSecureNotes.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, SecureNotesActivity.class)));

        cardFileVault.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, FileVaultActivity.class)));

        cardSavedItems.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, SavedItemsActivity.class)));

        cardPasswordStrength.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, PasswordStrengthActivity.class)));

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(DashboardActivity.this, LoginActivity.class));
            finish();
        });

        btnDeleteAccount.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void checkAdminDeletedNotice() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            return;
        }

        String uid = user.getUid();
        userRef.child(uid).child("adminDeletedMessage").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                Boolean deleted = task.getResult().getValue(Boolean.class);
                if (Boolean.TRUE.equals(deleted)) {
                    new AlertDialog.Builder(DashboardActivity.this)
                            .setTitle("Notice from Admin")
                            .setMessage("Your saved data (Passwords, Notes, and Files) has been deleted by the Admin.")
                            .setCancelable(false)
                            .setPositiveButton("OK", (dialog, which) ->
                                    userRef.child(uid).child("adminDeletedMessage").removeValue())
                            .show();
                }
            }
        });
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to permanently delete your account and all saved data? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteAccountPermanently())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteAccountPermanently() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            return;
        }

        String uid = user.getUid();

        userRef.child(uid).removeValue().addOnCompleteListener(dbTask -> {
            user.delete().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(DashboardActivity.this, "Account deleted permanently", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    String error = task.getException() != null ? task.getException().getMessage() : "Delete failed. Please re-login and try again.";
                    Toast.makeText(DashboardActivity.this, error, Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}