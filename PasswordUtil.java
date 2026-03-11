package com.cineportal.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * PasswordUtil - Utility class for SHA-256 password hashing.
 * Ensures plaintext passwords are never stored in the database.
 */
public class PasswordUtil {

    private PasswordUtil() {} // Utility class — no instantiation

    /**
     * Hashes a plaintext password using SHA-256.
     * @param plainText The user's plaintext password
     * @return 64-character hex string (SHA-256 hash)
     */
    public static String hashPassword(String plainText) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(plainText.getBytes());

            // Convert bytes to hex string
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) hex.append('0');
                hex.append(h);
            }
            return hex.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available: " + e.getMessage());
        }
    }

    /**
     * Verifies a plaintext password against a stored hash.
     * @param plainText The password entered by user
     * @param storedHash The hash stored in the database
     * @return true if password matches, false otherwise
     */
    public static boolean verifyPassword(String plainText, String storedHash) {
        String inputHash = hashPassword(plainText);
        return inputHash.equals(storedHash);
    }
}
