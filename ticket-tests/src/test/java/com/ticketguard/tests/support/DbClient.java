package com.ticketguard.tests.support;

import com.ticketguard.tests.config.TestConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

// Reads the app's database directly, to check what the API really saved.
public final class DbClient {

    public record BookingRow(String reference, String customerEmail, long eventId, String seatNumber) {
    }

    private DbClient() {
    }

    public static String seatStatus(long eventId, String seatNumber) {
        String sql = "SELECT status FROM seats WHERE event_id = ? AND seat_number = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setString(2, seatNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Seat query failed", e);
        }
    }

    public static int bookingCountForSeat(long eventId, String seatNumber) {
        String sql = "SELECT COUNT(*) FROM bookings b JOIN seats s ON s.id = b.seat_id "
                + "WHERE s.event_id = ? AND s.seat_number = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setString(2, seatNumber);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Booking count query failed", e);
        }
    }

    public static int totalBookings() {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM bookings");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new IllegalStateException("Total bookings query failed", e);
        }
    }

    public static Optional<BookingRow> bookingByReference(String reference) {
        String sql = "SELECT b.reference, b.customer_email, s.event_id, s.seat_number "
                + "FROM bookings b JOIN seats s ON s.id = b.seat_id WHERE b.reference = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, reference);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new BookingRow(rs.getString(1), rs.getString(2),
                        rs.getLong(3), rs.getString(4)));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Booking query failed", e);
        }
    }

    private static Connection connect() throws SQLException {
        try {
            return DriverManager.getConnection(TestConfig.dbUrl(), TestConfig.dbUser(), TestConfig.dbPassword());
        } catch (SQLException e) {
            throw new SQLException("Could not open " + TestConfig.dbUrl()
                    + " - is the app running from ticket-app?", e);
        }
    }
}