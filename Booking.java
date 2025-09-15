package models;

import java.time.LocalDateTime;

public class Booking {
    private int bookingId;
    private int flightId;
    private int userId;
    private String passengerName;
    private LocalDateTime bookingDate;
    private String status;

    // Default constructor
    public Booking() {}

    // Parameterized constructor
    public Booking(int flightId, int userId, String passengerName, LocalDateTime bookingDate, String status) {
        this.flightId = flightId;
        this.userId = userId;
        this.passengerName = passengerName;
        this.bookingDate = bookingDate;
        this.status = status;
    }

    // Getters and Setters
    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getFlightId() {
        return flightId;
    }

    public void setFlightId(int flightId) {
        this.flightId = flightId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
