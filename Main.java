import models.User;
import models.Flight;
import models.Booking;
import services.UserService;
import services.FlightService;
import services.BookingService;
import utils.PasswordUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final UserService userService = new UserService();
    private static final FlightService flightService = new FlightService();
    private static final BookingService bookingService = new BookingService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Airline Reservation System ===");
            System.out.println("1. Register User");
            System.out.println("2. Login User");
            System.out.println("3. Add Flight");
            System.out.println("4. View Flights");
            System.out.println("5. Book Ticket");
            System.out.println("6. View Bookings");
            System.out.println("7. Search Flights");
            System.out.println("8. Cancel Booking");
            System.out.println("9. Exit");
            System.out.print("Choose an option: ");

            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input. Please enter a number between 1 and 9.");
                scanner.nextLine();
                continue;
            }
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1: registerUser(); break;
                case 2: loginUser(); break;
                case 3: addFlight(); break;
                case 4: viewFlights(); break;
                case 5: bookTicket(); break;
                case 6: viewBookings(); break;
                case 7: searchFlights(); break;
                case 8: cancelBooking(); break;
                case 9: System.exit(0);
                default: System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // ========================= REGISTER =========================
    private static void registerUser() {
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            System.out.println("Invalid email format.");
            return;
        }

        System.out.print("Password: ");
        String password = scanner.nextLine();
        if (password.length() < 6) {
            System.out.println("Password must be at least 6 characters long.");
            return;
        }

        String hashedPassword = PasswordUtil.hashPassword(password);
        User user = new User(name, email, hashedPassword);
        if (userService.registerUser(user)) {
            System.out.println("User registered successfully!");
        } else {
            System.out.println("Registration failed. Email might already exist.");
        }
    }

    // ========================= LOGIN =========================
    private static void loginUser() {
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            System.out.println("Invalid email format.");
            return;
        }

        System.out.print("Password: ");
        String password = scanner.nextLine();

        User user = userService.getUserByEmail(email);
        if (user != null && user.getPasswordHash().equals(PasswordUtil.hashPassword(password))) {
            System.out.println("Login successful! Welcome " + user.getName());
        } else {
            System.out.println("Invalid email or password.");
        }
    }

    // ========================= ADD FLIGHT =========================
    private static void addFlight() {
        System.out.print("Flight Name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Flight name cannot be empty.");
            return;
        }

        System.out.print("Source: ");
        String source = scanner.nextLine().trim();
        if (source.isEmpty()) {
            System.out.println("Source cannot be empty.");
            return;
        }

        System.out.print("Destination: ");
        String destination = scanner.nextLine().trim();
        if (destination.isEmpty() || destination.equalsIgnoreCase(source)) {
            System.out.println("Invalid destination.");
            return;
        }

        LocalDateTime departure, arrival;
        try {
            System.out.print("Departure (YYYY-MM-DDTHH:MM): ");
            departure = LocalDateTime.parse(scanner.nextLine());
            System.out.print("Arrival (YYYY-MM-DDTHH:MM): ");
            arrival = LocalDateTime.parse(scanner.nextLine());
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Please use YYYY-MM-DDTHH:MM.");
            return;
        }

        if (arrival.isBefore(departure)) {
            System.out.println("Arrival time must be after departure time.");
            return;
        }

        System.out.print("Price: ");
        if (!scanner.hasNextDouble()) {
            System.out.println("Invalid price format.");
            scanner.nextLine();
            return;
        }
        double price = scanner.nextDouble();
        scanner.nextLine(); // consume newline
        if (price <= 0) {
            System.out.println("Price must be greater than 0.");
            return;
        }

        Flight flight = new Flight(name, source, destination, departure, arrival, price);
        if (flightService.addFlight(flight)) {
            System.out.println("Flight added successfully!");
        } else {
            System.out.println("Failed to add flight.");
        }
    }

    // ========================= VIEW FLIGHTS =========================
    private static void viewFlights() {
        List<Flight> flights = flightService.getAllFlights();
        if (flights.isEmpty()) {
            System.out.println("No flights available.");
            return;
        }
        for (Flight flight : flights) {
            System.out.println(flight.getFlightId() + ". " + flight.getName() + " | " +
                    flight.getSource() + " -> " + flight.getDestination() +
                    " | Departure: " + flight.getDepartureTime() +
                    " | Arrival: " + flight.getArrivalTime() +
                    " | Price: " + flight.getPrice());
        }
    }

    // ========================= BOOK TICKET =========================
    private static void bookTicket() {
        try {
            System.out.print("User ID: ");
            if (!scanner.hasNextInt()) {
                System.out.println("Invalid User ID.");
                scanner.nextLine();
                return;
            }
            int userId = scanner.nextInt();
            scanner.nextLine();

            User user = userService.getUserById(userId);
            if (user == null) {
                System.out.println("User not found with ID: " + userId);
                return;
            }

            List<Flight> flights = flightService.getAllFlights();
            if (flights.isEmpty()) {
                System.out.println("No flights available.");
                return;
            }
            System.out.println("Available Flights:");
            flights.forEach(f -> System.out.println(f.getFlightId() + ": " + f.getName() +
                    " | " + f.getSource() + " -> " + f.getDestination() +
                    " | Departure: " + f.getDepartureTime() +
                    " | Arrival: " + f.getArrivalTime() +
                    " | Price: " + f.getPrice()));

            System.out.print("Enter Flight ID to book: ");
            if (!scanner.hasNextInt()) {
                System.out.println("Invalid Flight ID.");
                scanner.nextLine();
                return;
            }
            int flightId = scanner.nextInt();
            scanner.nextLine();

            Flight flight = flightService.getFlightById(flightId);
            if (flight == null) {
                System.out.println("Flight not found with ID: " + flightId);
                return;
            }

            System.out.print("Passenger Name: ");
            String passengerName = scanner.nextLine().trim();
            if (passengerName.isEmpty()) {
                System.out.println("Passenger name cannot be empty.");
                return;
            }

            Booking booking = new Booking(flightId, userId, passengerName, LocalDateTime.now(), "Confirmed");

            if (bookingService.addBooking(booking)) {
                System.out.println("Booking successful!");
                System.out.println("\n==== Ticket Summary ====");
                System.out.println("Passenger Name : " + passengerName);
                System.out.println("User Name      : " + user.getName());
                System.out.println("Flight Name    : " + flight.getName());
                System.out.println("From           : " + flight.getSource());
                System.out.println("To             : " + flight.getDestination());
                System.out.println("Departure Time : " + flight.getDepartureTime());
                System.out.println("Arrival Time   : " + flight.getArrivalTime());
                System.out.println("Booking Date   : " + booking.getBookingDate());
                System.out.println("Price          : " + flight.getPrice());
                System.out.println("Status         : " + booking.getStatus());
                System.out.println("========================\n");
            } else {
                System.out.println("Booking failed.");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            scanner.nextLine();
        }
    }

    // ========================= VIEW BOOKINGS =========================
    private static void viewBookings() {
        List<Booking> bookings = bookingService.getAllBookings();
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        for (Booking booking : bookings) {
            System.out.println(booking.getBookingId() + ". UserID: " + booking.getUserId() +
                    " | FlightID: " + booking.getFlightId() +
                    " | Passenger: " + booking.getPassengerName() +
                    " | Date: " + booking.getBookingDate() +
                    " | Status: " + booking.getStatus());
        }
    }

    // ========================= SEARCH FLIGHTS =========================
    private static void searchFlights() {
        System.out.print("Enter Source: ");
        String source = scanner.nextLine().trim();
        if (source.isEmpty()) {
            System.out.println("Source cannot be empty.");
            return;
        }

        System.out.print("Enter Destination: ");
        String destination = scanner.nextLine().trim();
        if (destination.isEmpty() || destination.equalsIgnoreCase(source)) {
            System.out.println("Invalid destination.");
            return;
        }

        List<Flight> flights = flightService.searchFlights(source, destination);
        if (flights.isEmpty()) {
            System.out.println("No flights found!");
        } else {
            System.out.println("Available Flights:");
            flights.forEach(f -> System.out.println(f.getFlightId() + ": " + f.getName() +
                    " | Departure: " + f.getDepartureTime() +
                    " | Arrival: " + f.getArrivalTime() +
                    " | Price: " + f.getPrice()));
        }
    }

    // ========================= CANCEL BOOKING =========================
    private static void cancelBooking() {
        System.out.print("Enter Booking ID to cancel: ");
        if (!scanner.hasNextInt()) {
            System.out.println("Invalid Booking ID.");
            scanner.nextLine();
            return;
        }
        int bookingId = scanner.nextInt();
        scanner.nextLine();
        if (bookingService.cancelBooking(bookingId)) {
            System.out.println("Booking cancelled successfully!");
        } else {
            System.out.println("Booking cancellation failed.");
        }
    }
}
