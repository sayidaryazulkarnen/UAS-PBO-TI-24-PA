package com.roombooking.dao;

import com.roombooking.model.enums.PaymentStatus;
import com.roombooking.util.DBConnection;

import java.sql.*;

public class PaymentDAO {

    public void createPayment(int bookingId, double amount, String method) {
        String sql = "INSERT INTO payments (booking_id, amount, method, status, paid_at) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ps.setDouble(2, amount);
            ps.setString(3, method);
            ps.setString(4, PaymentStatus.PENDING.name());
            ps.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void updateStatus(int bookingId, PaymentStatus status) {
        String sql = "UPDATE payments SET status=? WHERE booking_id=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setInt(2, bookingId);
            ps.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public boolean isPaid(int bookingId) {
        String sql = "SELECT status FROM payments WHERE booking_id=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return PaymentStatus.PAID.name().equals(rs.getString("status"));
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return false;
    }

    public boolean existsByBooking(int bookingId) {
        String sql = "SELECT COUNT(*) FROM payments WHERE booking_id=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public PaymentStatus getStatus(int bookingId) {
        String sql = "SELECT status FROM payments WHERE booking_id=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return PaymentStatus.valueOf(rs.getString("status"));
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public boolean exists(int bookingId) {
        String sql = "SELECT COUNT(*) FROM payments WHERE booking_id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public boolean deleteByBookingId(int bookingId) {

    String sql = "DELETE FROM payments WHERE booking_id = ?";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, bookingId);
        ps.executeUpdate();
        return true;

    } catch (Exception e) {
        e.printStackTrace();
    }

    return false;
}


}