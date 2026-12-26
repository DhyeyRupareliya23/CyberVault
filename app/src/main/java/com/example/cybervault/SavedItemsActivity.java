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

public class SavedItemsActivity extends AppCompatActivity {

    private EditText etSearch;
    private Button btnFilterAll, btnFilterPasswords, btnFilterNotes, btnFilterFiles, btnBackDashboard;
    private LinearLayout llItemsContainer;

    private ArrayList<VaultItem> allItems;
    private String currentCategory = "ALL";
    private DatabaseReference userRef;
    private FirebaseAuth mAuth;

    private static class VaultItem {
        String category;
        String text;
        String path;

        VaultItem(String category, String text, String path) {
            this.category = category;
            this.text = text;
            this.path = path;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_items);

        mAuth = FirebaseAuth.getInstance();
        String uid = mAuth.getCurrentUser().getUid();
        userRef = FirebaseDatabase.getInstance().getReference("Users").child(uid);

        etSearch = findViewById(R.id.etSearch);
        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterPasswords = findViewById(R.id.btnFilterPasswords);
        btnFilterNotes = findViewById(R.id.btnFilterNotes);
        btnFilterFiles = findViewById(R.id.btnFilterFiles);
        btnBackDashboard = findViewById(R.id.btnBackDashboard);
        llItemsContainer = findViewById(R.id.llItemsContainer);

        allItems = new ArrayList<>();

        loadAllItems();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnFilterAll.setOnClickListener(v -> selectCategory("ALL"));
        btnFilterPasswords.setOnClickListener(v -> selectCategory("PASSWORD"));
        btnFilterNotes.setOnClickListener(v -> selectCategory("NOTE"));
        btnFilterFiles.setOnClickListener(v -> selectCategory("FILE"));

        btnBackDashboard.setOnClickListener(v -> goToDashboard());
    }

    private void selectCategory(String category) {
        currentCategory = category;

        btnFilterAll.setBackgroundColor(Color.parseColor(category.equals("ALL") ? "#000000" : "#E2E8F0"));
        btnFilterAll.setTextColor(Color.parseColor(category.equals("ALL") ? "#FFFFFF" : "#000000"));

        btnFilterPasswords.setBackgroundColor(Color.parseColor(category.equals("PASSWORD") ? "#000000" : "#E2E8F0"));
        btnFilterPasswords.setTextColor(Color.parseColor(category.equals("PASSWORD") ? "#FFFFFF" : "#000000"));

        btnFilterNotes.setBackgroundColor(Color.parseColor(category.equals("NOTE") ? "#000000" : "#E2E8F0"));
        btnFilterNotes.setTextColor(Color.parseColor(category.equals("NOTE") ? "#FFFFFF" : "#000000"));

        btnFilterFiles.setBackgroundColor(Color.parseColor(category.equals("FILE") ? "#000000" : "#E2E8F0"));
        btnFilterFiles.setTextColor(Color.parseColor(category.equals("FILE") ? "#FFFFFF" : "#000000"));

        applyFilter();
    }

    private void loadAllItems() {
        userRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allItems.clear();

                for (DataSnapshot passSnap : snapshot.child("Passwords").getChildren()) {
                    String key = passSnap.getKey();
                    String title = passSnap.child("title").getValue(String.class);
                    String username = passSnap.child("username").getValue(String.class);
                    String password = passSnap.child("password").getValue(String.class);
                    if (key != null && title != null) {
                        String text = "[PASSWORD] " + title + "\nUser: " + username + " | Pass: " + password;
                        allItems.add(new VaultItem("PASSWORD", text, "Passwords/" + key));
                    }
                }

                for (DataSnapshot noteSnap : snapshot.child("Notes").getChildren()) {
                    String key = noteSnap.getKey();
                    String title = noteSnap.child("title").getValue(String.class);
                    String content = noteSnap.child("content").getValue(String.class);
                    if (key != null && title != null) {
                        String text = "[NOTE] " + title + "\n" + content;
                        allItems.add(new VaultItem("NOTE", text, "Notes/" + key));
                    }
                }

                for (DataSnapshot fileSnap : snapshot.child("Files").getChildren()) {
                    String key = fileSnap.getKey();
                    String fileName = fileSnap.child("fileName").getValue(String.class);
                    Long fileSizeKb = fileSnap.child("fileSizeKb").getValue(Long.class);
                    if (key != null && fileName != null) {
                        String text = "[FILE] " + fileName + " (" + fileSizeKb + " KB)";
                        allItems.add(new VaultItem("FILE", text, "Files/" + key));
                    }
                }

                Collections.sort(allItems, (a, b) -> a.text.compareToIgnoreCase(b.text));
                applyFilter();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SavedItemsActivity.this, "Failed to load items", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyFilter() {
        String query = etSearch.getText().toString().trim().toLowerCase();
        llItemsContainer.removeAllViews();

        int count = 0;
        for (VaultItem item : allItems) {
            boolean matchesCategory = currentCategory.equals("ALL") || item.category.equals(currentCategory);
            boolean matchesSearch = query.isEmpty() || item.text.toLowerCase().contains(query);

            if (matchesCategory && matchesSearch) {
                count++;
                TextView tv = new TextView(this);
                tv.setText(item.text);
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

                tv.setOnClickListener(v -> new AlertDialog.Builder(SavedItemsActivity.this)
                        .setTitle("Delete Item")
                        .setMessage("Delete this item?\n\n" + item.text)
                        .setPositiveButton("Delete", (dialog, which) -> deleteItem(item.path))
                        .setNegativeButton("Cancel", null)
                        .show());

                llItemsContainer.addView(tv);
            }
        }

        if (count == 0) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No saved items found");
            tvEmpty.setTextColor(Color.parseColor("#64748B"));
            tvEmpty.setTextSize(14f);
            tvEmpty.setPadding(16, 40, 16, 16);
            llItemsContainer.addView(tvEmpty);
        }
    }

    private void deleteItem(String path) {
        userRef.child(path).removeValue().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(SavedItemsActivity.this, "Item deleted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(SavedItemsActivity.this, "Delete failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void goToDashboard() {
        Intent intent = new Intent(SavedItemsActivity.this, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}