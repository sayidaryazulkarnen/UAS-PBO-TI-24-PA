package com.roombooking.model;

import com.roombooking.model.enums.BookingStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Booking {

    private int bookingId;
    private int userId;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private BookingStatus status;
    private List<Room> rooms = new ArrayList<>();
    

    public Booking() {
    }

    public Booking(int userId, LocalDate checkInDate, LocalDate checkOutDate) {
        this.userId = userId;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.status = BookingStatus.PENDING;
    }

    public long getTotalNights() {
        return checkOutDate.toEpochDay() - checkInDate.toEpochDay();
    }

    public double getTotalPrice() {
        double total = 0;
        for (Room room : rooms) {
            total += room.getPrice();
        }
        return total * getTotalNights();
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public void setCheckOutDate(LocalDate checkOutDate) {
        this.checkOutDate = checkOutDate;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public void setRooms(List<Room> rooms) {
        this.rooms = rooms;
    }

    @Override
    public String toString() {
        return "Booking #" + bookingId +
                " | User: " + userId +
                " | " + checkInDate + " → " + checkOutDate +
                " | Status: " + status + 
                " | Rooms: " + rooms;
    }
}
