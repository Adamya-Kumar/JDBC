package project.busTraveling;

import java.sql.*;
import java.util.Scanner;

public class Driver {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/travelling"; // your database name
    private static final String USER = "root";
    private static final String PASSWORD = "0000";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Scanner input = new Scanner(System.in)) {

            Class.forName("com.mysql.cj.jdbc.Driver");

            while (true) {
                System.out.println("\n===== BUS TRAVELLING SYSTEM =====");
                System.out.println("1. Show Available Buses");
                System.out.println("2. Book a Ticket");
                System.out.println("3. View All Bookings");
                System.out.println("4. Exit");
                System.out.print("Choose option: ");
                int choice = input.nextInt();

                switch (choice) {
                    case 1 -> showAvailableBuses(conn);
                    case 2 -> bookTicket(conn, input);
                    case 3 -> showAllBookings(conn);
                    case 4 -> {
                        System.out.println("Thank you for using the system!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Try again!");
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void showAvailableBuses(Connection conn) throws SQLException {
        String query = "SELECT * FROM bus WHERE isAvaiable = 1";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            System.out.println("\n--- Available Buses ---");
            while (rs.next()) {
                System.out.println("Bus No: " + rs.getInt("bus_no")
                        + " | Source: " + rs.getString("source")
                        + " | Destination: " + rs.getString("dest")
                        + " | Capacity: " + rs.getInt("capacity")
                        + " | Date: " + rs.getString("booking_date"));
            }
        }
    }

    private static void bookTicket(Connection conn, Scanner input) throws SQLException {
        System.out.print("Enter Bus No: ");
        int busId = input.nextInt();

        if (!busExists(conn, busId)) {
            System.out.println("❌ Bus not found!");
            return;
        }

        int availableSeats = getAvailableSeats(conn, busId);
        if (availableSeats <= 0) {
            System.out.println("❌ No seats available for this bus.");
            return;
        }

        System.out.print("Enter Passenger Name: ");
        input.nextLine(); // consume newline
        String name = input.nextLine();

        System.out.print("Enter Age: ");
        int age = input.nextInt();

        System.out.print("Enter Ticket Amount: ");
        double amount = input.nextDouble();

        System.out.print("Enter Payment Mode (ONLINE/CASH/UNPAID): ");
        String payment = input.next().toUpperCase();

        String insertQuery = "INSERT INTO booking (booking_id, bus_id, name, age, bus_amount, bus_payment_mode) VALUES (?, ?, ?, ?, ?, ?)";
        int bookingId = generateBookingId(conn);

        try (PreparedStatement ps = conn.prepareStatement(insertQuery)) {
            ps.setInt(1, bookingId);
            ps.setInt(2, busId);
            ps.setString(3, name);
            ps.setInt(4, age);
            ps.setDouble(5, amount);
            ps.setString(6, payment);
            ps.executeUpdate();
            System.out.println("✅ Booking successful! Booking ID: " + bookingId);
        }
    }

    private static void showAllBookings(Connection conn) throws SQLException {
        String query = """
                SELECT b.booking_id, b.name, b.age, b.bus_amount, b.bus_payment_mode,
                       bs.source, bs.dest, bs.booking_date
                FROM booking b
                JOIN bus bs ON b.bus_id = bs.bus_no
                """;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            System.out.println("\n--- All Bookings ---");
            while (rs.next()) {
                System.out.println("Booking ID: " + rs.getInt("booking_id")
                        + " | Name: " + rs.getString("name")
                        + " | Bus: " + rs.getString("source") + " → " + rs.getString("dest")
                        + " | Amount: " + rs.getDouble("bus_amount")
                        + " | Mode: " + rs.getString("bus_payment_mode"));
            }
        }
    }

    private static boolean busExists(Connection conn, int busId) throws SQLException {
        String query = "SELECT COUNT(*) FROM bus WHERE bus_no = ?";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, busId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        }
        return false;
    }

    private static int generateBookingId(Connection conn) throws SQLException {
        String query = "SELECT IFNULL(MAX(booking_id), 0) + 1 FROM booking";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 1;
    }

    private static int getAvailableSeats(Connection conn, int busId) throws SQLException {
        String query = """
                SELECT b.capacity - COUNT(k.booking_id) AS available
                FROM bus b
                LEFT JOIN booking k ON b.bus_no = k.bus_id
                WHERE b.bus_no = ?
                GROUP BY b.bus_no, b.capacity
                """;
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, busId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("available");
        }
        return 0;
    }
}
