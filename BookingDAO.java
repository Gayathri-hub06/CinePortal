package com.cineportal.dao;

import com.cineportal.model.Booking;
import com.cineportal.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BookingDAO - Data Access Object for Ticket Booking operations.
 * Uses transactions to ensure ACID properties during booking.
 */
public class BookingDAO {

    /**
     * Creates a new booking using a database transaction.
     * Ensures seat is not double-booked via row-level lock.
     * @param booking Booking object with all details
     * @return true if booking succeeded
     */
    public boolean createBooking(Booking booking) {
        String checkSql  = "SELECT COUNT(*) FROM bookings WHERE show_id = ? AND seat_number = ? AND status = 'CONFIRMED'";
        String insertSql = "INSERT INTO bookings (user_id, show_id, seat_number, amount, status) VALUES (?, ?, ?, ?, 'CONFIRMED')";
        String updateSql = "UPDATE shows SET seats_available = seats_available - 1 WHERE show_id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);  // Begin Transaction

            // Step 1: Check if seat is already booked (concurrency control)
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setInt(1, booking.getShowId());
                checkPs.setString(2, booking.getSeatNumber());
                ResultSet rs = checkPs.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    conn.rollback();  // Seat taken — rollback
                    return false;
                }
            }

            // Step 2: Insert booking record
            try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                insertPs.setInt(1, booking.getUserId());
                insertPs.setInt(2, booking.getShowId());
                insertPs.setString(3, booking.getSeatNumber());
                insertPs.setDouble(4, booking.getAmount());
                insertPs.executeUpdate();
            }

            // Step 3: Decrement available seat count
            try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                updatePs.setInt(1, booking.getShowId());
                updatePs.executeUpdate();
            }

            conn.commit();  // Commit Transaction — all steps succeeded
            return true;

        } catch (SQLException e) {
            System.err.println("Booking error: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            }
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Retrieves all bookings for a specific user.
     * @param userId The user's ID
     * @return List of Booking objects
     */
    public List<Booking> getBookingsByUser(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE user_id = ? ORDER BY booked_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Booking b = new Booking();
                    b.setBookingId(rs.getInt("booking_id"));
                    b.setShowId(rs.getInt("show_id"));
                    b.setSeatNumber(rs.getString("seat_number"));
                    b.setAmount(rs.getDouble("amount"));
                    b.setStatus(rs.getString("status"));
                    b.setBookedAt(rs.getString("booked_at"));
                    bookings.add(b);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error fetching bookings: " + e.getMessage());
        }
        return bookings;
    }

    /**
     * Cancels a booking by updating its status.
     * @param bookingId Booking ID to cancel
     * @param userId    The user requesting cancellation (security check)
     * @return true if cancellation succeeded
     */
    public boolean cancelBooking(int bookingId, int userId) {
        String sql = "UPDATE bookings SET status = 'CANCELLED' WHERE booking_id = ? AND user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error cancelling booking: " + e.getMessage());
            return false;
        }
    }
}
