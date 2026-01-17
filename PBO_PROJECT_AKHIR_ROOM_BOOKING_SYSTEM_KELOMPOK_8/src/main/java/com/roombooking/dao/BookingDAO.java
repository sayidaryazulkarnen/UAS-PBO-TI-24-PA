package com.roombooking.dao;

import com.roombooking.model.Booking;
import com.roombooking.model.enums.BookingStatus;
import com.roombooking.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    private BookingRoomDAO bookingRoomDAO = new BookingRoomDAO();

    public int create(Booking booking) {

        String sql = "INSERT INTO bookings (user_id, check_in, check_out, status) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, booking.getUserId());
            ps.setDate(2, Date.valueOf(booking.getCheckInDate()));
            ps.setDate(3, Date.valueOf(booking.getCheckOutDate()));
            ps.setString(4, booking.getStatus().name());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next())
                return rs.getInt(1);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public List<Booking> findByUserId(int userId) {

        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE user_id = ? ORDER BY created_at DESC";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapBooking(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Booking> findPending() {

        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, p.status AS payment_status FROM bookings b JOIN payments p ON b.booking_id = p.booking_id WHERE p.status = 'PENDING' ORDER BY created_at ASC";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapBooking(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateStatus(int bookingId, BookingStatus status) {

        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setInt(2, bookingId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public Booking findById(int bookingId) {

        String sql = "SELECT * FROM bookings WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapBooking(rs);
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    private Booking mapBooking(ResultSet rs) throws Exception {

        Booking booking = new Booking();
        booking.setBookingId(rs.getInt("booking_id"));
        booking.setUserId(rs.getInt("user_id"));
        booking.setCheckInDate(rs.getDate("check_in").toLocalDate());
        booking.setCheckOutDate(rs.getDate("check_out").toLocalDate());
        booking.setStatus(BookingStatus.valueOf(rs.getString("status")));

        booking.setRooms(
                bookingRoomDAO.findRoomsByBookingId(booking.getBookingId()));

        return booking;
    }

    public boolean hasApprovedRoomConflict(
            LocalDate start,
            LocalDate end,
            List<Integer> roomIds) {

        for (int roomId : roomIds) {

            String sql = "SELECT COUNT(*) " +
                    "FROM bookings b " +
                    "JOIN booking_rooms br ON b.booking_id = br.booking_id " +
                    "WHERE b.status = 'APPROVED' " +
                    "AND br.room_id = ? " +
                    "AND NOT (b.check_out <= ? OR b.check_in >= ?)";

            try (Connection conn = DBConnection.getConnection();
                    PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, roomId);
                ps.setDate(2, Date.valueOf(start));
                ps.setDate(3, Date.valueOf(end));

                ResultSet rs = ps.executeQuery();
                rs.next();

                if (rs.getInt(1) > 0)
                    return true;

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return false;
    }

    public List<Booking> findByStatuses(BookingStatus... statuses) {

        StringBuilder sql = new StringBuilder(
                "SELECT * FROM bookings WHERE status IN (");

        for (int i = 0; i < statuses.length; i++) {
            sql.append("?");
            if (i < statuses.length - 1)
                sql.append(",");
        }
        sql.append(")");

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < statuses.length; i++) {
                ps.setString(i + 1, statuses[i].name());
            }

            ResultSet rs = ps.executeQuery();
            List<Booking> list = new ArrayList<>();

            while (rs.next()) {
                list.add(mapBooking(rs));
            }
            return list;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public boolean delete(int bookingId) {

    String sql = "DELETE FROM bookings WHERE booking_id = ?";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, bookingId);
        return ps.executeUpdate() > 0;

    } catch (Exception e) {
        e.printStackTrace();
    }

    return false;
}


}
