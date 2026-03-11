package com.cineportal.model;

/**
 * Booking Model - Represents a ticket booking in the Cinema Portal.
 */
public class Booking {

    private int bookingId;
    private int userId;
    private int showId;
    private String seatNumber;
    private double amount;
    private String status;    // CONFIRMED, CANCELLED, PENDING
    private String bookedAt;

    // Default Constructor
    public Booking() {}

    // Parameterized Constructor
    public Booking(int bookingId, int userId, int showId,
                   String seatNumber, double amount, String status) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.showId = showId;
        this.seatNumber = seatNumber;
        this.amount = amount;
        this.status = status;
    }

    // Getters and Setters
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getShowId() { return showId; }
    public void setShowId(int showId) { this.showId = showId; }

    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getBookedAt() { return bookedAt; }
    public void setBookedAt(String bookedAt) { this.bookedAt = bookedAt; }
}
