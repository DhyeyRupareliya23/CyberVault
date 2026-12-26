package com.example.cybervault;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvTotalUsers;
    private EditText etSearchUsers;
    private LinearLayout llUsersContainer;
    private Button btnAdminLogout;
    private DatabaseReference usersRef, blockedRef;
    private FirebaseAuth mAuth;
    private ArrayList<UserItem> allUsers;

    private static class UserItem {
        String uid;
        String name;
        String email;
        long passCount;
        long noteCount;
        long fileCount;

        UserItem(String uid, String name, String email, long passCount, long noteCount, long fileCount) {
            this.uid = uid;
            this.name = name;
            this.email = email;
            this.passCount = passCount;
            this.noteCount = noteCount;
            this.fileCount = fileCount;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");
        blockedRef = FirebaseDatabase.getInstance().getReference("BlockedUsers");

        tvTotalUsers = findViewById(R.id.tvTotalUsers);
        etSearchUsers = findViewById(R.id.etSearchUsers);
        llUsersContainer = findViewById(R.id.llUsersContainer);
        btnAdminLogout = findViewById(R.id.btnAdminLogout);

        allUsers = new ArrayList<>();

        loadAllUsers();

        etSearchUsers.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterAndDisplayUsers();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnAdminLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(AdminDashboardActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void loadAllUsers() {
        usersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allUsers.clear();

                for (DataSnapshot userSnap : snapshot.getChildren()) {
                    String uid = userSnap.getKey();
                    String name = userSnap.child("name").getValue(String.class);
                    String email = userSnap.child("email").getValue(String.class);

                    long passCount = userSnap.child("Passwords").getChildrenCount();
                    long noteCount = userSnap.child("Notes").getChildrenCount();
                    long fileCount = userSnap.child("Files").getChildrenCount();

                    if (uid != null) {
                        String displayName = name != null ? name : "Unknown User";
                        String displayEmail = email != null ? email : "No Email";
                        allUsers.add(new UserItem(uid, displayName, displayEmail, passCount, noteCount, fileCount));
                    }
                }

                Collections.sort(allUsers, (a, b) -> a.name.compareToIgnoreCase(b.name));
                filterAndDisplayUsers();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AdminDashboardActivity.this, "Failed to load users", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterAndDisplayUsers() {
        String query = etSearchUsers.getText().toString().trim().toLowerCase();
        llUsersContainer.removeAllViews();
        int count = 0;

        for (UserItem user : allUsers) {
            boolean matches = query.isEmpty()
                    || user.name.toLowerCase().contains(query)
                    || user.email.toLowerCase().contains(query);

            if (matches) {
                count++;
                String text = user.name + "\n" + user.email +
                        "\nPasswords: " + user.passCount + " | Notes: " + user.noteCount + " | Files: " + user.fileCount;

                TextView tv = new TextView(AdminDashboardActivity.this);
                tv.setText(text);
                tv.setTextColor(Color.parseColor("#000000"));
                tv.setTextSize(14f);
                tv.setPadding(36, 30, 36, 30);
                tv.setBackgroundColor(Color.parseColor("#F8FAFC"));

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                params.setMargins(0, 0, 0, 20);
                tv.setLayoutParams(params);

                tv.setOnClickListener(v -> showUserOptions(user));
                llUsersContainer.addView(tv);
            }
        }

        tvTotalUsers.setText("Total Users: " + count + " | Tap a user for options");

        if (count == 0) {
            TextView tvEmpty = new TextView(AdminDashboardActivity.this);
            tvEmpty.setText("No matching users found");
            tvEmpty.setTextColor(Color.parseColor("#64748B"));
            tvEmpty.setTextSize(14f);
            tvEmpty.setPadding(16, 40, 16, 16);
            llUsersContainer.addView(tvEmpty);
        }
    }

    private void showUserOptions(UserItem user) {
        String[] options = {
                "Delete Passwords Only (" + user.passCount + ")",
                "Delete Notes Only (" + user.noteCount + ")",
                "Delete Files Only (" + user.fileCount + ")",
                "Delete All Data (Send Notice)",
                "Delete Account Permanently"
        };

        new AlertDialog.Builder(AdminDashboardActivity.this)
                .setTitle(user.name)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        deleteSpecificCategory(user.uid, "Passwords");
                    } else if (which == 1) {
                        deleteSpecificCategory(user.uid, "Notes");
                    } else if (which == 2) {
                        deleteSpecificCategory(user.uid, "Files");
                    } else if (which == 3) {
                        deleteUserDataOnly(user.uid);
                    } else {
                        deleteAccountPermanently(user.uid);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteSpecificCategory(String uid, String category) {
        usersRef.child(uid).child(category).removeValue().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                usersRef.child(uid).child("adminDeletedMessage").setValue(true);
                Toast.makeText(AdminDashboardActivity.this, category + " deleted & notice sent", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(AdminDashboardActivity.this, "Failed to delete " + category, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteUserDataOnly(String uid) {
        usersRef.child(uid).child("Passwords").removeValue();
        usersRef.child(uid).child("Notes").removeValue();
        usersRef.child(uid).child("Files").removeValue();
        usersRef.child(uid).child("adminDeletedMessage").setValue(true)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(AdminDashboardActivity.this, "All user data deleted & notice sent", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(AdminDashboardActivity.this, "Delete failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void deleteAccountPermanently(String uid) {
        blockedRef.child(uid).setValue(true).addOnCompleteListener(blockTask -> {
            usersRef.child(uid).removeValue().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(AdminDashboardActivity.this, "Account deleted & blocked permanently", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(AdminDashboardActivity.this, "Failed to delete account", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}