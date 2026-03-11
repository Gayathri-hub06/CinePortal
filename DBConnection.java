package com.cineportal.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection - Manages JDBC connection to MySQL database.
 * Uses DriverManager to create and return a Connection.
 */
public class DBConnection {

    // Database configuration constants
    private static final String DB_URL      = "jdbc:mysql://localhost:3306/cineportal_db";
    private static final String DB_USER     = "root";
    private static final String DB_PASSWORD = "yourpassword";
    private static final String DRIVER      = "com.mysql.cj.jdbc.Driver";

    // Private constructor - utility class, no instantiation
    private DBConnection() {}

    /**
     * Returns a live JDBC connection to the MySQL database.
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER);
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found: " + e.getMessage());
        }
    }

    /**
     * Safely closes a database connection.
     * @param conn Connection to close
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}
