package service;

import database.DBConnection;
import model.Booking;
import model.Flight;
import model.Hotel;
import model.PackageDeal;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service layer coordinating hotel CRUD, booking transactions, invoice exports, and report generation.
 * Mirrors the {@code RentalService} service architecture from the starter project blueprint.
 */
public class BookingManagementService implements CrudService<Hotel, String> {

    /**
     * Constructs a BookingManagementService instance.
     */
    public BookingManagementService() {
    }

    @Override
    public void create(Hotel entity) throws SQLException {
        addHotel(entity);
    }

    @Override
    public void update(Hotel entity) throws SQLException {
        updateHotel(entity);
    }

    @Override
    public void delete(String id) throws SQLException {
        deleteHotel(id);
    }

    @Override
    public List<Hotel> search(String query) throws SQLException {
        return searchHotels(query);
    }

    // ==================== HOTEL CRUD ====================

    /**
     * Adds a new hotel listing to the MySQL database.
     *
     * @param hotel hotel entity
     * @throws SQLException on database error
     */
    public void addHotel(Hotel hotel) throws SQLException {
        if (hotel == null) {
            return;
        }
        String sql = "INSERT INTO hotels(hotel_id, name, location, rating, price_per_night) VALUES(?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hotel.getHotelId());
            ps.setString(2, hotel.getName());
            ps.setString(3, hotel.getLocation());
            ps.setDouble(4, hotel.getRating());
            ps.setDouble(5, hotel.getPricePerNight());
            ps.executeUpdate();
        }
    }

    /**
     * Updates an existing hotel listing in the database.
     *
     * @param hotel updated hotel entity
     * @throws SQLException on database error
     */
    public void updateHotel(Hotel hotel) throws SQLException {
        if (hotel == null) {
            return;
        }
        String sql = "UPDATE hotels SET name = ?, location = ?, rating = ?, price_per_night = ? WHERE hotel_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hotel.getName());
            ps.setString(2, hotel.getLocation());
            ps.setDouble(3, hotel.getRating());
            ps.setDouble(4, hotel.getPricePerNight());
            ps.setString(5, hotel.getHotelId());
            ps.executeUpdate();
        }
    }

    /**
     * Deletes a hotel record from the database by ID.
     *
     * @param hotelId hotel identifier
     * @throws SQLException on database error
     */
    public void deleteHotel(String hotelId) throws SQLException {
        String sql = "DELETE FROM hotels WHERE hotel_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hotelId);
            ps.executeUpdate();
        }
    }

    /**
     * Retrieves all hotels from the database.
     *
     * @return list of hotels
     * @throws SQLException on database error
     */
    public List<Hotel> getAllHotels() throws SQLException {
        List<Hotel> list = new ArrayList<>();
        String sql = "SELECT * FROM hotels";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Hotel(
                        rs.getString("hotel_id"),
                        rs.getString("name"),
                        rs.getString("location"),
                        rs.getDouble("rating"),
                        rs.getDouble("price_per_night")
                ));
            }
        }
        return list;
    }

    /**
     * Filters hotels matching a location query.
     *
     * @param query search location
     * @return list of matching hotels
     * @throws SQLException on database error
     */
    public List<Hotel> searchHotels(String query) throws SQLException {
        List<Hotel> list = new ArrayList<>();
        String sql = "SELECT * FROM hotels WHERE location LIKE ? OR name LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + query + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Hotel(
                            rs.getString("hotel_id"),
                            rs.getString("name"),
                            rs.getString("location"),
                            rs.getDouble("rating"),
                            rs.getDouble("price_per_night")
                    ));
                }
            }
        }
        return list;
    }

    // ==================== BOOKINGS ====================

    /**
     * Creates a new booking in the database.
     *
     * @param username   customer username
     * @param flightId   flight ID
     * @param hotelId    hotel ID
     * @param totalPrice booking total
     * @throws SQLException on database error
     */
    public void createBooking(String username, String flightId, String hotelId, double totalPrice) throws SQLException {
        String sql = "INSERT INTO bookings(username, flight_id, hotel_id, total_price) VALUES(?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, flightId != null && !flightId.isEmpty() ? flightId : null);
            ps.setString(3, hotelId != null && !hotelId.isEmpty() ? hotelId : null);
            ps.setDouble(4, totalPrice);
            ps.executeUpdate();
        }
    }

    /**
     * Cancels / deletes a booking by ID.
     *
     * @param bookingId booking identifier
     * @throws SQLException on database error
     */
    public void cancelBooking(int bookingId) throws SQLException {
        String sql = "DELETE FROM bookings WHERE booking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ps.executeUpdate();
        }
    }

    /**
     * Retrieves all bookings from the database.
     *
     * @param currentUser logged-in user
     * @param isAdmin     whether user is admin
     * @return list of bookings
     * @throws SQLException on database error
     */
    public List<Booking> getBookings(String currentUser, boolean isAdmin) throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = isAdmin ? "SELECT * FROM bookings" : "SELECT * FROM bookings WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!isAdmin) {
                ps.setString(1, currentUser);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Booking(
                            rs.getInt("booking_id"),
                            rs.getString("username"),
                            rs.getString("flight_id"),
                            rs.getString("hotel_id"),
                            rs.getDouble("total_price")
                    ));
                }
            }
        }
        return list;
    }

    /**
     * Validates flight/hotel existence and destination matching, then creates a new booking.
     *
     * @param username customer username
     * @param flightId optional flight ID
     * @param hotelId  optional hotel ID
     * @throws IllegalArgumentException if flight/hotel is missing or destinations do not match
     * @throws SQLException             on database error
     */
    public void createBookingWithValidation(String username, String flightId, String hotelId) throws SQLException {
        String cleanFlightId = flightId != null ? flightId.trim() : "";
        String cleanHotelId = hotelId != null ? hotelId.trim() : "";
        if (cleanFlightId.isEmpty() && cleanHotelId.isEmpty()) {
            throw new IllegalArgumentException("Please enter at least a Flight ID or Hotel ID.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            double total = calculateValidatedTotal(conn, cleanFlightId, cleanHotelId);
            String sql = "INSERT INTO bookings(username, flight_id, hotel_id, total_price) VALUES(?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, cleanFlightId.isEmpty() ? null : cleanFlightId);
                ps.setString(3, cleanHotelId.isEmpty() ? null : cleanHotelId);
                ps.setDouble(4, total);
                ps.executeUpdate();
            }
        }
    }

    /**
     * Updates an existing booking's flight and/or hotel after validating existence and destination match.
     *
     * @param bookingId booking identifier
     * @param flightId  updated flight ID
     * @param hotelId   updated hotel ID
     * @throws IllegalArgumentException if flight/hotel is missing or destinations do not match
     * @throws SQLException             on database error
     */
    public void updateBooking(int bookingId, String flightId, String hotelId) throws SQLException {
        String cleanFlightId = flightId != null ? flightId.trim() : "";
        String cleanHotelId = hotelId != null ? hotelId.trim() : "";
        if (cleanFlightId.isEmpty() && cleanHotelId.isEmpty()) {
            throw new IllegalArgumentException("A booking must contain a flight or hotel.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            double total = calculateValidatedTotal(conn, cleanFlightId, cleanHotelId);
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE bookings SET flight_id = ?, hotel_id = ?, total_price = ? WHERE booking_id = ?")) {
                ps.setString(1, cleanFlightId.isEmpty() ? null : cleanFlightId);
                ps.setString(2, cleanHotelId.isEmpty() ? null : cleanHotelId);
                ps.setDouble(3, total);
                ps.setInt(4, bookingId);
                ps.executeUpdate();
            }
        }
    }

    /**
     * Searches bookings by customer username or flight identifier, scoped to the caller's role.
     *
     * @param query       search substring
     * @param currentUser logged-in username
     * @param isAdmin     whether the user is an administrator
     * @return matching bookings
     * @throws SQLException on database error
     */
    public List<Booking> searchBookings(String query, String currentUser, boolean isAdmin) throws SQLException {
        if (query == null || query.isBlank()) {
            return getBookings(currentUser, isAdmin);
        }
        List<Booking> list = new ArrayList<>();
        String pattern = "%" + query.trim().toLowerCase() + "%";
        String sql = isAdmin
                ? "SELECT * FROM bookings WHERE LOWER(username) LIKE ? OR LOWER(IFNULL(flight_id, '')) LIKE ?"
                : "SELECT * FROM bookings WHERE username = ? AND LOWER(IFNULL(flight_id, '')) LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (isAdmin) {
                ps.setString(1, pattern);
                ps.setString(2, pattern);
            } else {
                ps.setString(1, currentUser);
                ps.setString(2, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Booking(
                            rs.getInt("booking_id"),
                            rs.getString("username"),
                            rs.getString("flight_id"),
                            rs.getString("hotel_id"),
                            rs.getDouble("total_price")
                    ));
                }
            }
        }
        return list;
    }

    /**
     * Builds destination-matched flight and hotel package deals from the database.
     *
     * @return list of matched {@link PackageDeal} objects
     * @throws SQLException on database error
     */
    public List<PackageDeal> getDestinationMatchedPackages() throws SQLException {
        List<Flight> flights = new ArrayList<>();
        List<Hotel> hotels = new ArrayList<>();
        List<PackageDeal> packages = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection()) {
            try (Statement stmt1 = conn.createStatement();
                 ResultSet rsF = stmt1.executeQuery("SELECT * FROM flights")) {
                while (rsF.next()) {
                    flights.add(new Flight(
                            rsF.getString("flight_id"),
                            rsF.getString("departure"),
                            rsF.getString("departure_time"),
                            rsF.getString("arrival"),
                            rsF.getString("arrival_time"),
                            rsF.getDouble("price")
                    ));
                }
            }

            try (Statement stmt2 = conn.createStatement();
                 ResultSet rsH = stmt2.executeQuery("SELECT * FROM hotels")) {
                while (rsH.next()) {
                    hotels.add(new Hotel(
                            rsH.getString("hotel_id"),
                            rsH.getString("name"),
                            rsH.getString("location"),
                            rsH.getDouble("rating"),
                            rsH.getDouble("price_per_night")
                    ));
                }
            }
        }

        for (Flight f : flights) {
            for (Hotel h : hotels) {
                if (PackageDeal.isDestinationMatch(f.getArrival(), h.getLocation())) {
                    packages.add(new PackageDeal(f, h));
                }
            }
        }
        return packages;
    }

    /**
     * Retrieves formatted booking history rows for a specific customer.
     * Each row contains: bookingId (Integer), flightId (String), flightRoute (String),
     * hotelId (String), hotelName (String), totalPrice (Double).
     *
     * @param username customer username
     * @return list of history row arrays
     * @throws SQLException on database error
     */
    public List<Object[]> getCustomerHistory(String username) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT b.booking_id, b.flight_id, b.hotel_id, b.total_price, "
                + "f.departure, f.arrival, h.name AS hotel_name "
                + "FROM bookings b "
                + "LEFT JOIN flights f ON b.flight_id = f.flight_id "
                + "LEFT JOIN hotels h ON b.hotel_id = h.hotel_id "
                + "WHERE b.username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String flightId = rs.getString("flight_id");
                    String hotelId = rs.getString("hotel_id");
                    String dep = rs.getString("departure");
                    String arr = rs.getString("arrival");
                    String flightRoute = (dep != null && arr != null) ? (dep + " -> " + arr) : "None";
                    String hotelName = rs.getString("hotel_name");
                    if (hotelName == null) {
                        hotelName = "None";
                    }

                    rows.add(new Object[]{
                            rs.getInt("booking_id"),
                            flightId != null ? flightId : "N/A",
                            flightRoute,
                            hotelId != null ? hotelId : "N/A",
                            hotelName,
                            rs.getDouble("total_price")
                    });
                }
            }
        }
        return rows;
    }

    /**
     * Generates a plain-text travel itinerary and invoice summary for the given booking.
     *
     * @param bookingId booking identifier
     * @return formatted itinerary and invoice text
     * @throws SQLException on database error
     */
    public String generateItineraryText(int bookingId) throws SQLException {
        String username = "";
        String flightId = null;
        String hotelId = null;
        double totalPrice = 0.0;

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM bookings WHERE booking_id = ?")) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return "Booking ID " + bookingId + " not found.";
                    }
                    username = rs.getString("username");
                    flightId = rs.getString("flight_id");
                    hotelId = rs.getString("hotel_id");
                    totalPrice = rs.getDouble("total_price");
                }
            }

            StringBuilder content = new StringBuilder();
            content.append("=== TRAVEL ITINERARY & INVOICE ===\n");
            content.append("Booking ID: ").append(bookingId).append("\n");
            content.append("Customer: ").append(username).append("\n\n");

            if (flightId != null) {
                try (PreparedStatement psF = conn.prepareStatement("SELECT * FROM flights WHERE flight_id = ?")) {
                    psF.setString(1, flightId);
                    try (ResultSet rsF = psF.executeQuery()) {
                        if (rsF.next()) {
                            content.append("[FLIGHT DETAILS]\n")
                                    .append("Flight ID: ").append(rsF.getString("flight_id")).append("\n")
                                    .append("From: ").append(rsF.getString("departure")).append(" (").append(rsF.getString("departure_time")).append(" HRS)\n")
                                    .append("To: ").append(rsF.getString("arrival")).append(" (").append(rsF.getString("arrival_time")).append(" HRS)\n")
                                    .append("Price: $").append(String.format("%.2f", rsF.getDouble("price"))).append("\n\n");
                        }
                    }
                }
            } else {
                content.append("[FLIGHT DETAILS]: No flight booked.\n\n");
            }

            if (hotelId != null) {
                try (PreparedStatement psH = conn.prepareStatement("SELECT * FROM hotels WHERE hotel_id = ?")) {
                    psH.setString(1, hotelId);
                    try (ResultSet rsH = psH.executeQuery()) {
                        if (rsH.next()) {
                            content.append("[HOTEL DETAILS]\n")
                                    .append("Hotel: ").append(rsH.getString("name")).append("\n")
                                    .append("Location: ").append(rsH.getString("location")).append("\n")
                                    .append("Rating: ").append(rsH.getDouble("rating")).append(" Stars\n")
                                    .append("Price/Night: $").append(String.format("%.2f", rsH.getDouble("price_per_night"))).append("\n\n");
                        }
                    }
                }
            } else {
                content.append("[HOTEL DETAILS]: No hotel booked.\n\n");
            }

            content.append("------------------------------------\n");
            content.append("TOTAL AMOUNT: $").append(totalPrice).append("\n");
            content.append("====================================");
            return content.toString();
        }
    }

    private double calculateValidatedTotal(Connection conn, String flightId, String hotelId) throws SQLException {
        double total = 0.0;
        String arrival = null;
        String location = null;

        if (!flightId.isEmpty()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT arrival, price FROM flights WHERE flight_id = ?")) {
                ps.setString(1, flightId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Flight ID '" + flightId + "' not found.");
                    }
                    arrival = rs.getString("arrival");
                    total += rs.getDouble("price");
                }
            }
        }

        if (!hotelId.isEmpty()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT location, price_per_night FROM hotels WHERE hotel_id = ?")) {
                ps.setString(1, hotelId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Hotel ID '" + hotelId + "' not found.");
                    }
                    location = rs.getString("location");
                    total += rs.getDouble("price_per_night");
                }
            }
        }

        if (arrival != null && location != null && !PackageDeal.isDestinationMatch(arrival, location)) {
            throw new IllegalArgumentException("Destination mismatch! Flight arrival ('" + arrival
                    + "') does not match hotel location ('" + location + "').");
        }
        return total;
    }

    // ==================== ADMINISTRATIVE REPORT GENERATION ====================

    /**
     * Generates a comprehensive summary report of booking transactions, total revenue, and activity.
     *
     * @return formatted report string
     * @throws SQLException on database error
     */
    public String generateSystemSummaryReport() throws SQLException {
        int totalBookings = 0;
        double totalRevenue = 0;
        Map<String, Integer> customerActivity = new HashMap<>();

        String sql = "SELECT username, total_price FROM bookings";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                totalBookings++;
                totalRevenue += rs.getDouble("total_price");
                String user = rs.getString("username");
                customerActivity.put(user, customerActivity.getOrDefault(user, 0) + 1);
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=====================================================\n");
        sb.append("         TRAVEL BOOKING SYSTEM - EXECUTIVE REPORT   \n");
        sb.append("=====================================================\n\n");
        sb.append(String.format("Total Completed Bookings : %d\n", totalBookings));
        sb.append(String.format("Gross System Revenue     : $%,.2f\n", totalRevenue));
        sb.append(String.format("Average Booking Value    : $%,.2f\n\n", totalBookings > 0 ? (totalRevenue / totalBookings) : 0.0));
        sb.append("Customer Transaction Activity Breakdown:\n");
        sb.append("-----------------------------------------------------\n");
        if (customerActivity.isEmpty()) {
            sb.append("No booking activity found.\n");
        } else {
            for (Map.Entry<String, Integer> entry : customerActivity.entrySet()) {
                sb.append(String.format(" - %-20s : %d bookings\n", entry.getKey(), entry.getValue()));
            }
        }
        sb.append("=====================================================\n");
        return sb.toString();
    }

    /**
     * Generates a structured CSV representation of the system executive report.
     *
     * @return CSV formatted executive report string
     * @throws SQLException on database error
     */
    public String generateExecutiveReportCsv() throws SQLException {
        int totalBookings = 0;
        double totalRevenue = 0;
        Map<String, Integer> customerActivity = new HashMap<>();
        Map<String, Double> customerExpenditure = new HashMap<>();

        String sql = "SELECT username, total_price FROM bookings";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                totalBookings++;
                double price = rs.getDouble("total_price");
                totalRevenue += price;
                String user = rs.getString("username");
                customerActivity.put(user, customerActivity.getOrDefault(user, 0) + 1);
                customerExpenditure.put(user, customerExpenditure.getOrDefault(user, 0.0) + price);
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Section,Metric,Value\n");
        sb.append("Executive Summary,Total Completed Bookings,").append(totalBookings).append("\n");
        sb.append("Executive Summary,Gross System Revenue,$").append(String.format("%.2f", totalRevenue)).append("\n");
        sb.append("Executive Summary,Average Booking Value,$").append(String.format("%.2f", totalBookings > 0 ? (totalRevenue / totalBookings) : 0.0)).append("\n");
        sb.append("Executive Summary,Generated At,").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n\n");

        sb.append("Customer Breakdown,Username,Total Bookings,Total Expenditure ($)\n");
        for (Map.Entry<String, Integer> entry : customerActivity.entrySet()) {
            String u = entry.getKey();
            sb.append("Customer,")
                    .append(u).append(",")
                    .append(entry.getValue()).append(",")
                    .append(String.format("%.2f", customerExpenditure.getOrDefault(u, 0.0)))
                    .append("\n");
        }
        return sb.toString();
    }

    /**
     * Exports the executive report as a CSV file to the designated file location.
     *
     * @param targetFile destination file
     * @throws SQLException on database error
     * @throws IOException  on file write error
     */
    public void exportExecutiveReportCsv(File targetFile) throws SQLException, IOException {
        String csv = generateExecutiveReportCsv();
        try (FileWriter writer = new FileWriter(targetFile)) {
            writer.write(csv);
        }
    }

    /**
     * Generates a formatted Markdown invoice string for a specific booking.
     *
     * @param bookingId the target booking identifier
     * @return formatted Markdown invoice string
     * @throws SQLException on database error
     */
    public String generateInvoiceMarkdown(int bookingId) throws SQLException {
        String username = "";
        String flightId = "";
        String hotelId = "";
        double totalPrice = 0.0;

        String fDep = "N/A", fArr = "N/A", fDepTime = "N/A", fArrTime = "N/A";
        double fPrice = 0.0;
        String hName = "N/A", hLoc = "N/A";
        double hRating = 0.0, hPrice = 0.0;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM bookings WHERE booking_id = ?")) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    username = rs.getString("username");
                    flightId = rs.getString("flight_id");
                    hotelId = rs.getString("hotel_id");
                    totalPrice = rs.getDouble("total_price");
                } else {
                    return "# Invoice Error\nBooking ID " + bookingId + " not found.";
                }
            }
        }

        if (flightId != null && !flightId.isBlank()) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT * FROM flights WHERE flight_id = ?")) {
                ps.setString(1, flightId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        fDep = rs.getString("departure");
                        fArr = rs.getString("arrival");
                        fDepTime = rs.getString("departure_time");
                        fArrTime = rs.getString("arrival_time");
                        fPrice = rs.getDouble("price");
                    }
                }
            }
        }

        if (hotelId != null && !hotelId.isBlank()) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT * FROM hotels WHERE hotel_id = ?")) {
                ps.setString(1, hotelId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        hName = rs.getString("name");
                        hLoc = rs.getString("location");
                        hRating = rs.getDouble("rating");
                        hPrice = rs.getDouble("price_per_night");
                    }
                }
            }
        }

        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        StringBuilder sb = new StringBuilder();
        sb.append("# TRAVEL BOOKING SYSTEM — OFFICIAL INVOICE\n\n");
        sb.append("**Invoice Reference:** INV-").append(bookingId).append("  \n");
        sb.append("**Customer Account:** ").append(username).append("  \n");
        sb.append("**Issue Date:** ").append(now).append("  \n\n");
        sb.append("## Itinerary Details\n\n");
        sb.append("| Component | Item / Identifier | Details | Price |\n");
        sb.append("| :--- | :--- | :--- | :--- |\n");
        sb.append("| **Flight** | ").append(flightId != null ? flightId : "None").append(" | ")
                .append(fDep).append(" (").append(fDepTime).append(") \u2192 ")
                .append(fArr).append(" (").append(fArrTime).append(") | $")
                .append(String.format("%.2f", fPrice)).append(" |\n");
        sb.append("| **Hotel** | ").append(hotelId != null ? hotelId : "None").append(" | ")
                .append(hName).append(" (").append(hLoc).append(", ").append(hRating).append(" \u2605) | $")
                .append(String.format("%.2f", hPrice)).append(" |\n\n");
        sb.append("## Billing Breakdown\n\n");
        double combined = fPrice + hPrice;
        double discount = combined > totalPrice ? (combined - totalPrice) : 0.0;
        sb.append("- **Catalog Subtotal:** $").append(String.format("%.2f", combined)).append("\n");
        if (discount > 0.001) {
            sb.append("- **Package Deal Savings:** -$").append(String.format("%.2f", discount)).append("\n");
        }
        sb.append("- **Total Amount Charged:** **$").append(String.format("%.2f", totalPrice)).append("**\n\n");
        sb.append("*(Thank you for booking with Travel Booking System!)*\n");

        return sb.toString();
    }

    /**
     * Generates a CSV invoice string for a specific booking.
     *
     * @param bookingId the target booking identifier
     * @return CSV formatted invoice string
     * @throws SQLException on database error
     */
    public String generateInvoiceCsv(int bookingId) throws SQLException {
        String username = "";
        String flightId = "";
        String hotelId = "";
        double totalPrice = 0.0;
        double fPrice = 0.0;
        double hPrice = 0.0;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM bookings WHERE booking_id = ?")) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    username = rs.getString("username");
                    flightId = rs.getString("flight_id");
                    hotelId = rs.getString("hotel_id");
                    totalPrice = rs.getDouble("total_price");
                }
            }
        }

        if (flightId != null && !flightId.isBlank()) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT price FROM flights WHERE flight_id = ?")) {
                ps.setString(1, flightId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) fPrice = rs.getDouble("price");
                }
            }
        }

        if (hotelId != null && !hotelId.isBlank()) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT price_per_night FROM hotels WHERE hotel_id = ?")) {
                ps.setString(1, hotelId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) hPrice = rs.getDouble("price_per_night");
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Invoice Property,Value\n");
        sb.append("Invoice ID,INV-").append(bookingId).append("\n");
        sb.append("Customer Username,").append(username).append("\n");
        sb.append("Flight ID,").append(flightId != null ? flightId : "None").append("\n");
        sb.append("Flight Price,").append(String.format("%.2f", fPrice)).append("\n");
        sb.append("Hotel ID,").append(hotelId != null ? hotelId : "None").append("\n");
        sb.append("Hotel Price/Night,").append(String.format("%.2f", hPrice)).append("\n");
        sb.append("Total Price Charged,").append(String.format("%.2f", totalPrice)).append("\n");
        return sb.toString();
    }

    /**
     * Exports a booking invoice as a Markdown file.
     *
     * @param bookingId  booking identifier
     * @param targetFile destination file
     * @throws SQLException on database error
     * @throws IOException  on file write error
     */
    public void exportInvoiceMarkdown(int bookingId, File targetFile) throws SQLException, IOException {
        String md = generateInvoiceMarkdown(bookingId);
        try (FileWriter writer = new FileWriter(targetFile)) {
            writer.write(md);
        }
    }

    /**
     * Exports a booking invoice as a CSV file.
     *
     * @param bookingId  booking identifier
     * @param targetFile destination file
     * @throws SQLException on database error
     * @throws IOException  on file write error
     */
    public void exportInvoiceCsv(int bookingId, File targetFile) throws SQLException, IOException {
        String csv = generateInvoiceCsv(bookingId);
        try (FileWriter writer = new FileWriter(targetFile)) {
            writer.write(csv);
        }
    }
}
