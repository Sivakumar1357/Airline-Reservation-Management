package services;

import models.Flight;
import utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FlightService {

    public boolean addFlight(Flight flight) {
        if (flight.getName() == null || flight.getName().isEmpty()) {
            System.out.println("Invalid flight name.");
            return false;
        }
        if (flight.getSource() == null || flight.getSource().isEmpty()) {
            System.out.println("Invalid source.");
            return false;
        }
        if (flight.getDestination() == null || flight.getDestination().isEmpty() ||
                flight.getSource().equalsIgnoreCase(flight.getDestination())) {
            System.out.println("Invalid destination.");
            return false;
        }
        if (flight.getDepartureTime() == null || flight.getArrivalTime() == null ||
                flight.getArrivalTime().isBefore(flight.getDepartureTime())) {
            System.out.println("Invalid departure or arrival time.");
            return false;
        }
        if (flight.getPrice() <= 0) {
            System.out.println("Price must be greater than 0.");
            return false;
        }

        String sql = "INSERT INTO flights (name, source, destination, departure_time, arrival_time, price) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, flight.getName());
            stmt.setString(2, flight.getSource());
            stmt.setString(3, flight.getDestination());
            stmt.setTimestamp(4, Timestamp.valueOf(flight.getDepartureTime()));
            stmt.setTimestamp(5, Timestamp.valueOf(flight.getArrivalTime()));
            stmt.setDouble(6, flight.getPrice());

            int rowsInserted = stmt.executeUpdate();
            return rowsInserted > 0;

        } catch (SQLException e) {
            System.out.println("Error inserting flight: " + e.getMessage());
            return false;
        }
    }

    public List<Flight> getAllFlights() {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT * FROM flights";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Flight flight = new Flight();
                flight.setFlightId(rs.getInt("flight_id"));
                flight.setName(rs.getString("name"));
                flight.setSource(rs.getString("source"));
                flight.setDestination(rs.getString("destination"));
                flight.setDepartureTime(rs.getTimestamp("departure_time").toLocalDateTime());
                flight.setArrivalTime(rs.getTimestamp("arrival_time").toLocalDateTime());
                flight.setPrice(rs.getDouble("price"));
                flights.add(flight);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return flights;
    }

    public Flight getFlightById(int flightId) {
        if (flightId <= 0) {
            return null;
        }
        String sql = "SELECT * FROM flights WHERE flight_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, flightId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Flight flight = new Flight();
                flight.setFlightId(rs.getInt("flight_id"));
                flight.setName(rs.getString("name"));
                flight.setSource(rs.getString("source"));
                flight.setDestination(rs.getString("destination"));
                flight.setDepartureTime(rs.getTimestamp("departure_time").toLocalDateTime());
                flight.setArrivalTime(rs.getTimestamp("arrival_time").toLocalDateTime());
                flight.setPrice(rs.getDouble("price"));
                return flight;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Flight> searchFlights(String source, String destination) {
        List<Flight> flights = new ArrayList<>();
        if (source == null || source.isEmpty() || destination == null || destination.isEmpty() ||
                source.equalsIgnoreCase(destination)) {
            System.out.println("Invalid search criteria.");
            return flights;
        }
        String sql = "SELECT * FROM flights WHERE source = ? AND destination = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, source);
            stmt.setString(2, destination);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Flight flight = new Flight();
                flight.setFlightId(rs.getInt("flight_id"));
                flight.setName(rs.getString("name"));
                flight.setSource(rs.getString("source"));
                flight.setDestination(rs.getString("destination"));
                flight.setDepartureTime(rs.getTimestamp("departure_time").toLocalDateTime());
                flight.setArrivalTime(rs.getTimestamp("arrival_time").toLocalDateTime());
                flight.setPrice(rs.getDouble("price"));
                flights.add(flight);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return flights;
    }
}
