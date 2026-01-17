package com.roombooking.dao;

import com.roombooking.model.Room;
import com.roombooking.model.enums.RoomType;
import com.roombooking.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BookingRoomDAO {

    public void save(int bookingId, int roomId) {

        String sql = "INSERT INTO booking_rooms (booking_id, room_id) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ps.setInt(2, roomId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Room> findRoomsByBookingId(int bookingId) {

        List<Room> rooms = new ArrayList<>();

        String sql = "SELECT r.* FROM rooms r " +
                "JOIN booking_rooms br ON r.room_id = br.room_id " +
                "WHERE br.booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rooms.add(new Room(
                        rs.getInt("room_id"),
                        rs.getString("room_number"),
                        RoomType.valueOf(rs.getString("room_type")),
                        rs.getDouble("price"),
                        rs.getString("status")));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return rooms;
    }

    public List<Integer> findRoomIdsByBooking(int bookingId) {
        List<Integer> list = new ArrayList<>();
        String sql = "SELECT room_id FROM booking_rooms WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(rs.getInt("room_id"));
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public boolean deleteByBookingId(int bookingId) {

    String sql = "DELETE FROM booking_rooms WHERE booking_id = ?";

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