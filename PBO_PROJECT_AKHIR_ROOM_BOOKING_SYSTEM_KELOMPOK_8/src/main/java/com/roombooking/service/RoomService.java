package com.roombooking.service;

import com.roombooking.dao.RoomDAO;
import com.roombooking.model.Room;

import java.time.LocalDate;
import java.util.List;

public class RoomService {

    private RoomDAO roomDAO = new RoomDAO();

    public List<Room> getAllRooms() {
        return roomDAO.findAll();
    }

    public List<Room> getAvailableRooms(LocalDate checkIn, LocalDate checkOut) {
        return roomDAO.findAvailableRooms(checkIn, checkOut);
    }

    public Room getById(int roomId) {
        return roomDAO.findById(roomId);
    }
}