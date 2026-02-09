package com.example.meditrack;

import com.google.firebase.Timestamp;

public class User {
    private String id;
    private String username;
    private String email;
    private String passwordHash;
    private String role;
    private Timestamp createdAt;


    public User() {}

    public User(String id, String username, String email, String passwordHash, String role, Timestamp createdAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = createdAt;
    }


    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
    public Timestamp getCreatedAt() { return createdAt; }


    public void setId(String id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setRole(String role) { this.role = role; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
