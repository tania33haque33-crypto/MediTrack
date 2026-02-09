package com.example.meditrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;

import java.util.Arrays;
import java.util.List;

public class SignupActivity extends AppCompatActivity {

    private EditText etRegUsername, etRegEmail, etRegPassword, etRegPassword2;
    private Button btnRegister;
    private TextView tvLoginLink;
    private RadioGroup rgRole;

    private UserRepository userRepo;


    private final List<String> adminEmails = Arrays.asList("admin1@gmail.com", "admin2@gmail.com");
    private final List<String> adminUsernames = Arrays.asList("admin1", "admin2");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        etRegUsername = findViewById(R.id.etRegUsername);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        etRegPassword2 = findViewById(R.id.etRegPassword2);
        btnRegister = findViewById(R.id.btnRegister);
        tvLoginLink = findViewById(R.id.tvLoginLink);
        rgRole = findViewById(R.id.rgRole);

        userRepo = new UserRepository();

        btnRegister.setOnClickListener(v -> handleSignup());
        tvLoginLink.setOnClickListener(v -> startActivity(new Intent(this, LoginActivity.class)));
    }

    private void handleSignup() {
        String username = etRegUsername.getText().toString().trim().toLowerCase();
        String email = etRegEmail.getText().toString().trim().toLowerCase();
        String password = etRegPassword.getText().toString();
        String password2 = etRegPassword2.getText().toString();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || password2.isEmpty()) {
            Toast.makeText(this, "⚠ Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(password2)) {
            Toast.makeText(this, "❌ Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedRoleId = rgRole.getCheckedRadioButtonId();
        if (selectedRoleId == -1) {
            Toast.makeText(this, "⚠ Please select a role", Toast.LENGTH_SHORT).show();
            return;
        }
        RadioButton selectedRoleButton = findViewById(selectedRoleId);
        String role = selectedRoleButton.getText().toString().trim().toLowerCase();

        if ("admin".equals(role)) {
            if (!adminEmails.contains(email) || !adminUsernames.contains(username)) {
                Toast.makeText(this, "❌ You are not authorized as admin", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        userRepo.getUserByEmail(email).addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                Toast.makeText(this, "❌ Email already registered", Toast.LENGTH_SHORT).show();
            } else {
                userRepo.getUserByUsername(username).addOnCompleteListener(task2 -> {
                    if (task2.isSuccessful() && task2.getResult() != null) {
                        Toast.makeText(this, "❌ Username already taken", Toast.LENGTH_SHORT).show();
                    } else {
                        String hashedPassword = PasswordUtils.hashPassword(password);

                        // 🔹 Add 'createdAt' timestamp
                        userRepo.addUser(username, email, hashedPassword, role, Timestamp.now())
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(this, "✅ Account created! Please login.", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(this, LoginActivity.class));
                                    finish();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "❌ Signup failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                                );
                    }
                });
            }
        });
    }
}
