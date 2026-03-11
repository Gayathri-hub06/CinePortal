package com.cineportal.dao;

import com.cineportal.model.User;
import com.cineportal.util.DBConnection;
import com.cineportal.util.PasswordUtil;

import java.sql.*;

/**
 * UserDAO - Data Access Object for User operations.
 * Handles registration, login authentication, and user lookup.
 */
public class UserDAO {

    /**
     * Registers a new user with SHA-256 hashed password.
     * @param user User object with plaintext password in passwordHash field
     * @return true if registration succeeded
     */
    public boolean registerUser(User user) {
        // Hash password before storing — never store plaintext!
        String hashedPassword = PasswordUtil.hashPassword(user.getPasswordHash());

        String sql = "INSERT INTO users (username, email, password_hash, role) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, hashedPassword);
            ps.setString(4, "USER");  // Default role

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error registering user: " + e.getMessage());
            return false;
        }
    }

    /**
     * Authenticates a user by email and password.
     * @param email User's email
     * @param plainPassword Plaintext password to verify
     * @return User object if credentials match, null otherwise
     */
    public User loginUser(String email, String plainPassword) {
        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);  // Parameterized — safe from SQL injection

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");

                    // Verify password using SHA-256
                    if (PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                        User user = new User();
                        user.setUserId(rs.getInt("user_id"));
                        user.setUsername(rs.getString("username"));
                        user.setEmail(rs.getString("email"));
                        user.setRole(rs.getString("role"));
                        return user;
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Login error: " + e.getMessage());
        }
        return null;  // Authentication failed
    }

    /**
     * Checks if an email is already registered.
     * @param email Email to check
     * @return true if email already exists
     */
    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error checking email: " + e.getMessage());
        }
        return false;
    }

    /**
     * Fetches a user by their user ID.
     * @param userId The user's ID
     * @return User object or null
     */
    public User getUserById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setRole(rs.getString("role"));
                    return user;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error fetching user: " + e.getMessage());
        }
        return null;
    }
}
