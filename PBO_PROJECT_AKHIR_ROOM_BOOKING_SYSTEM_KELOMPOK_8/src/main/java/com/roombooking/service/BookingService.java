package com.roombooking.service;

import com.roombooking.dao.BookingDAO;
import com.roombooking.dao.BookingRoomDAO;
import com.roombooking.dao.PaymentDAO;
import com.roombooking.model.Booking;
import com.roombooking.model.enums.BookingStatus;
import com.roombooking.model.enums.PaymentStatus;

import java.time.LocalDate;
import java.util.List;

public class BookingService {

    private BookingDAO bookingDAO = new BookingDAO();
    private BookingRoomDAO bookingRoomDAO = new BookingRoomDAO();
    private PaymentDAO paymentDAO = new PaymentDAO();

    public int createBooking(int userId, LocalDate checkIn, LocalDate checkOut, List<Integer> roomIds) {

        if (checkOut.isBefore(checkIn) || checkOut.isEqual(checkIn)) {
            throw new IllegalArgumentException("Check-out harus setelah check-in");
        }

        boolean conflict = bookingDAO.hasApprovedRoomConflict(
                checkIn,
                checkOut,
                roomIds);

        if (conflict) {
            throw new RuntimeException("Room already booked on selected date");
        }

        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setCheckInDate(checkIn);
        booking.setCheckOutDate(checkOut);
        booking.setStatus(BookingStatus.WAITING_PAID);

        int bookingId = bookingDAO.create(booking);

        if (bookingId == -1) {
            throw new RuntimeException("Gagal membuat booking");
        }

        for (int roomId : roomIds) {
            bookingRoomDAO.save(bookingId, roomId);
        }

        return bookingId;
    }

    public void approveBooking(int bookingId, int receptionistId) {

        PaymentStatus paymentStatus = paymentDAO.getStatus(bookingId);

        if (paymentStatus != PaymentStatus.PAID) {
            throw new RuntimeException("Payment not confirmed");
        }

        bookingDAO.updateStatus(bookingId, BookingStatus.APPROVED);
    }

    public void rejectBooking(int bookingId) {
        Booking booking = bookingDAO.findById(bookingId);

        if (booking.getStatus() == BookingStatus.APPROVED) {
            throw new RuntimeException("Approved booking cannot be rejected");
        }

        bookingDAO.updateStatus(bookingId, BookingStatus.REJECTED);
    }

    public List<Booking> getBookingsByUser(int userId) {
        return bookingDAO.findByUserId(userId);
    }

    public List<Booking> getPendingBookings() {
        return bookingDAO.findPending();
    }

    public List<Booking> getBookingsForReceptionist() {
        return bookingDAO.findByStatuses(
                BookingStatus.WAITING_PAID,
                BookingStatus.PENDING);
    }

    public void cancelBooking(int bookingId, int userId) {

        Booking booking = bookingDAO.findById(bookingId);

        if (booking == null) {
            throw new RuntimeException("Booking not found");
        }

        if (booking.getUserId() != userId) {
            throw new RuntimeException("Unauthorized");
        }

        if (booking.getStatus() == BookingStatus.APPROVED) {
            throw new RuntimeException("Approved booking cannot be cancelled");
        }

        if (booking.getStatus() == BookingStatus.REJECTED ||
                booking.getStatus() == BookingStatus.CANCELLED) {
            throw new RuntimeException("Booking already closed");
        }

        bookingDAO.updateStatus(bookingId, BookingStatus.CANCELLED);
    }

    public void deleteBooking(int bookingId, int userId) {
        Booking booking = bookingDAO.findById(bookingId);

        if (booking == null || booking.getUserId() != userId) {
            throw new RuntimeException("Unauthorized access");
        }

        if (booking.getStatus() != BookingStatus.REJECTED &&
                booking.getStatus() != BookingStatus.CANCELLED) {
            throw new RuntimeException("Booking cannot be deleted");
        }

        paymentDAO.deleteByBookingId(bookingId);
        bookingRoomDAO.deleteByBookingId(bookingId);
        bookingDAO.delete(bookingId);
    }

}