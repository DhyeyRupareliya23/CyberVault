package com.example.cybervault;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class FileVaultActivity extends AppCompatActivity {

    private static final int PICK_FILE_REQUEST = 1;
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    private Button btnSelectFile, btnSaveFile;
    private View btnBackDashboard;
    private TextView tvSelectedFile;

    private Uri selectedFileUri;
    private String selectedFileName = "";
    private long selectedFileSize = 0;

    private DatabaseReference fileRef;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file_vault);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(FileVaultActivity.this, LoginActivity.class));
            finish();
            return;
        }

        String uid = currentUser.getUid();
        fileRef = FirebaseDatabase.getInstance().getReference("Users").child(uid).child("Files");

        btnSelectFile = findViewById(R.id.btnSelectFile);
        btnSaveFile = findViewById(R.id.btnSaveFile);
        btnBackDashboard = findViewById(R.id.btnBackDashboard);
        tvSelectedFile = findViewById(R.id.tvSelectedFile);

        if (btnSelectFile != null) {
            btnSelectFile.setOnClickListener(v -> openFilePicker());
        }
        if (btnSaveFile != null) {
            btnSaveFile.setOnClickListener(v -> saveFileDetails());
        }
        if (btnBackDashboard != null) {
            btnBackDashboard.setOnClickListener(v -> goToDashboard());
        }
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(Intent.createChooser(intent, "Select File"), PICK_FILE_REQUEST);
        } catch (Exception e) {
            Toast.makeText(this, "No file manager found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_FILE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedFileUri = data.getData();
            selectedFileName = "Selected File";
            selectedFileSize = 0;

            Cursor cursor = null;
            try {
                cursor = getContentResolver().query(selectedFileUri, null, null, null, null);
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                    if (nameIndex != -1 && !cursor.isNull(nameIndex)) {
                        selectedFileName = cursor.getString(nameIndex);
                    }
                    if (sizeIndex != -1 && !cursor.isNull(sizeIndex)) {
                        selectedFileSize = cursor.getLong(sizeIndex);
                    }
                }
            } catch (Exception e) {
                Toast.makeText(this, "Could not read file details", Toast.LENGTH_SHORT).show();
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
            }

            if (selectedFileSize > MAX_FILE_SIZE) {
                selectedFileUri = null;
                selectedFileName = "";
                if (tvSelectedFile != null) {
                    tvSelectedFile.setText("File exceeds 10MB limit!");
                }
                Toast.makeText(this, "File must be under 10MB", Toast.LENGTH_LONG).show();
            } else {
                long sizeKb = selectedFileSize / 1024;
                if (tvSelectedFile != null) {
                    tvSelectedFile.setText(selectedFileName + " (" + sizeKb + " KB)");
                }
            }
        }
    }

    private void saveFileDetails() {
        if (selectedFileUri == null || selectedFileName.isEmpty()) {
            Toast.makeText(this, "Please select a valid file first", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = fileRef.push().getKey();
        if (id == null) {
            Toast.makeText(this, "Failed to generate file ID", Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, Object> data = new HashMap<>();
        data.put("id", id);
        data.put("fileName", selectedFileName);
        data.put("fileSizeKb", selectedFileSize / 1024);

        fileRef.child(id).setValue(data).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(FileVaultActivity.this, "File Saved to Vault!", Toast.LENGTH_SHORT).show();
                goToDashboard();
            } else {
                String error = task.getException() != null ? task.getException().getMessage() : "Save failed";
                Toast.makeText(FileVaultActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void goToDashboard() {
        Intent intent = new Intent(FileVaultActivity.this, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}