package services;

import models.Booking;
import utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingService {

    public boolean addBooking(Booking booking) {
        if (booking == null || booking.getPassengerName() == null || booking.getPassengerName().isEmpty()) {
            System.out.println("❌ Invalid booking data.");
            return false;
        }

        if (booking.getUserId() <= 0 || booking.getFlightId() <= 0) {
            System.out.println("❌ Invalid User ID or Flight ID.");
            return false;
        }

        String sql = "INSERT INTO bookings (flight_id, user_id, passenger_name, booking_date, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, booking.getFlightId());
            stmt.setInt(2, booking.getUserId());
            stmt.setString(3, booking.getPassengerName());
            stmt.setTimestamp(4, Timestamp.valueOf(booking.getBookingDate()));
            stmt.setString(5, booking.getStatus());

            int rowsInserted = stmt.executeUpdate();
            return rowsInserted > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    public boolean cancelBooking(int bookingId) {
        if (bookingId <= 0) {
            System.out.println("❌ Invalid Booking ID.");
            return false;
        }

        String sql = "UPDATE bookings SET status = 'Cancelled' WHERE booking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookingId);
            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setBookingId(rs.getInt("booking_id"));
        booking.setFlightId(rs.getInt("flight_id"));
        booking.setUserId(rs.getInt("user_id"));
        booking.setPassengerName(rs.getString("passenger_name"));
        booking.setBookingDate(rs.getTimestamp("booking_date").toLocalDateTime());
        booking.setStatus(rs.getString("status"));
        return booking;
    }
}
