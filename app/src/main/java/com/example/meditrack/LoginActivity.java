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

public class LoginActivity extends AppCompatActivity {

    private EditText etUsernameEmail, etPassword;
    private RadioGroup rgRole;
    private Button btnLogin;
    private TextView tvSignupLink;

    private UserRepository userRepo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsernameEmail = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        rgRole = findViewById(R.id.rgRole);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignupLink = findViewById(R.id.tvSignupLink);

        userRepo = new UserRepository();

        btnLogin.setOnClickListener(v -> handleLogin());
        tvSignupLink.setOnClickListener(v -> startActivity(new Intent(this, SignupActivity.class)));
    }

    private void handleLogin() {
        String input = etUsernameEmail.getText().toString().trim().toLowerCase();
        String password = etPassword.getText().toString().trim();

        if (input.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "⚠ Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedRoleId = rgRole.getCheckedRadioButtonId();
        if (selectedRoleId == -1) {
            Toast.makeText(this, "⚠ Please select a role", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedRoleButton = findViewById(selectedRoleId);
        String role = selectedRoleButton.getText().toString().toLowerCase();

        if (input.contains("@")) {
            userRepo.getUserByEmail(input)
                    .addOnSuccessListener(user -> validateUser(user, password, role))
                    .addOnFailureListener(e -> Toast.makeText(this, "❌ User not found", Toast.LENGTH_SHORT).show());
        } else {
            userRepo.getUserByUsername(input)
                    .addOnSuccessListener(user -> validateUser(user, password, role))
                    .addOnFailureListener(e -> Toast.makeText(this, "❌ User not found", Toast.LENGTH_SHORT).show());
        }
    }

    private void validateUser(User user, String password, String selectedRole) {
        if (user == null) {
            Toast.makeText(this, "❌ User not found", Toast.LENGTH_SHORT).show();
            return;
        }

        String storedRole = user.getRole() != null ? user.getRole().toLowerCase() : "";

        if (!PasswordUtils.verifyPassword(password, user.getPasswordHash())) {
            Toast.makeText(this, "❌ Incorrect password", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!storedRole.equals(selectedRole)) {
            Toast.makeText(this, "❌ Wrong role selected", Toast.LENGTH_SHORT).show();
            return;
        }


        CurrentUser.getInstance().setUser(user.getId(), user.getUsername(), user.getEmail());


        if ("admin".equals(storedRole)) {
            startActivity(new Intent(this, AdminDashboardActivity.class));
        } else {
            startActivity(new Intent(this, CustomerDashboardActivity.class));
        }
        finish();
    }
}
