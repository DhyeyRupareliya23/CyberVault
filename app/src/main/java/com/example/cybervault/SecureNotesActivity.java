package com.example.cybervault;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class SecureNotesActivity extends AppCompatActivity {

    private EditText etNoteTitle, etNoteContent;
    private TextView tvCharCount;
    private Button btnSaveNote, btnBackDashboard;
    private DatabaseReference notesRef;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_secure_note);

        mAuth = FirebaseAuth.getInstance();
        String uid = mAuth.getCurrentUser().getUid();
        notesRef = FirebaseDatabase.getInstance().getReference("Users").child(uid).child("Notes");

        etNoteTitle = findViewById(R.id.etNoteTitle);
        etNoteContent = findViewById(R.id.etNoteContent);
        tvCharCount = findViewById(R.id.tvCharCount);
        btnSaveNote = findViewById(R.id.btnSaveNote);
        btnBackDashboard = findViewById(R.id.btnBackDashboard);

        etNoteContent.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvCharCount.setText(s.length() + " / 100");
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnSaveNote.setOnClickListener(v -> saveNote());

        btnBackDashboard.setOnClickListener(v -> goToDashboard());
    }

    private void saveNote() {
        String title = etNoteTitle.getText().toString().trim();
        String content = etNoteContent.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etNoteTitle.setError("Title is required");
            return;
        }
        if (TextUtils.isEmpty(content)) {
            etNoteContent.setError("Note cannot be empty");
            return;
        }

        String id = notesRef.push().getKey();
        HashMap<String, Object> data = new HashMap<>();
        data.put("id", id);
        data.put("title", title);
        data.put("content", content);

        if (id != null) {
            notesRef.child(id).setValue(data).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(SecureNotesActivity.this, "Note Saved!", Toast.LENGTH_SHORT).show();
                    goToDashboard();
                } else {
                    String error = task.getException() != null ? task.getException().getMessage() : "Save failed";
                    Toast.makeText(SecureNotesActivity.this, error, Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    private void goToDashboard() {
        Intent intent = new Intent(SecureNotesActivity.this, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}