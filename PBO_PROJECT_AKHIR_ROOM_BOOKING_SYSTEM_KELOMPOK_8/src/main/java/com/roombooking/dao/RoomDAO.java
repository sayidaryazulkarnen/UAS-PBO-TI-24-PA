package com.roombooking.dao;

import com.roombooking.model.Room;
import com.roombooking.model.enums.RoomType;
import com.roombooking.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    public List<Room> findAll() {

        List<Room> rooms = new ArrayList<>();

        String sql = "SELECT room_id, room_number, room_type FROM rooms ORDER BY room_number";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Room room = new Room();
                room.setRoomId(rs.getInt("room_id"));
                room.setRoomNumber(rs.getString("room_number"));
                room.setRoomType(RoomType.valueOf(rs.getString("room_type")));

                rooms.add(room);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return rooms;
    }

    public List<Room> findAvailableRooms(LocalDate checkIn, LocalDate checkOut) {

        List<Room> rooms = new ArrayList<>();

        String sql = "SELECT * FROM rooms r " +
                "WHERE r.status = 'AVAILABLE' " +
                "AND r.room_id NOT IN ( " +
                "   SELECT br.room_id FROM bookings b " +
                "   JOIN booking_rooms br ON b.booking_id = br.booking_id " +
                "   WHERE b.status = 'APPROVED' " +
                "   AND NOT (b.check_out <= ? OR b.check_in >= ?) " +
                ")";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(checkIn));
            ps.setDate(2, java.sql.Date.valueOf(checkOut));

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rooms.add(mapRoom(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return rooms;
    }

    public Room findById(int roomId) {

        String sql = "SELECT * FROM rooms WHERE room_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapRoom(rs);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private Room mapRoom(ResultSet rs) throws Exception {
        return new Room(
                rs.getInt("room_id"),
                rs.getString("room_number"),
                RoomType.valueOf(rs.getString("room_type")),
                rs.getDouble("price"),
                rs.getString("status"));
    }
}
