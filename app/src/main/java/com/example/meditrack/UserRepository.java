package com.example.meditrack;

import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class UserRepository {
    private final FirebaseFirestore db;

    public UserRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public Task<User> getUserByEmail(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        return db.collection("users")
                .whereEqualTo("email", normalizedEmail)
                .limit(1)
                .get()
                .continueWith(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        DocumentSnapshot doc = task.getResult().getDocuments().get(0);
                        User user = doc.toObject(User.class);
                        if (user != null) {
                            user.setId(doc.getId()); // ✅ Set Firestore document ID
                        }
                        return user;
                    }
                    return null;
                });
    }

    public Task<User> getUserByUsername(String username) {
        String normalizedUsername = username.trim().toLowerCase();
        return db.collection("users")
                .whereEqualTo("username", normalizedUsername)
                .limit(1)
                .get()
                .continueWith(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        DocumentSnapshot doc = task.getResult().getDocuments().get(0);
                        User user = doc.toObject(User.class);
                        if (user != null) {
                            user.setId(doc.getId()); // ✅ Set Firestore document ID
                        }
                        return user;
                    }
                    return null;
                });
    }

    public Task<Void> addUser(String username, String email, String passwordHash, String role, Timestamp createdAt) {
        Map<String, Object> user = new HashMap<>();
        user.put("username", username.trim().toLowerCase());
        user.put("email", email.trim().toLowerCase());
        user.put("passwordHash", passwordHash);
        user.put("role", role.trim().toLowerCase());
        user.put("createdAt", createdAt != null ? createdAt : FieldValue.serverTimestamp());

        return db.collection("users").document().set(user);
    }

    public Task<Void> addUser(String username, String email, String passwordHash, String role) {
        return addUser(username, email, passwordHash, role, null);
    }
}
