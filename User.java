package com.cineportal.model;

/**
 * User Model - Represents a registered user in the Cinema Portal.
 */
public class User {

    private int userId;
    private String username;
    private String email;
    private String passwordHash;  // SHA-256 hashed password
    private String role;          // "USER" or "ADMIN"
    private String createdAt;

    // Default Constructor
    public User() {}

    // Parameterized Constructor
    public User(int userId, String username, String email,
                String passwordHash, String role) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    // Getters and Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.role);
    }
}
