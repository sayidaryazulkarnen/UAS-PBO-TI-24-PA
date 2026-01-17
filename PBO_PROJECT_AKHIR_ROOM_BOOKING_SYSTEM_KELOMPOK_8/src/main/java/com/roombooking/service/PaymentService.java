package com.roombooking.service;

import com.roombooking.dao.BookingDAO;
import com.roombooking.dao.PaymentDAO;
import com.roombooking.model.Booking;
import com.roombooking.model.enums.BookingStatus;
import com.roombooking.model.enums.PaymentStatus;

public class PaymentService {

    private PaymentDAO paymentDAO = new PaymentDAO();
    private BookingDAO bookingDAO = new BookingDAO();

    public void confirmPayment(int bookingId) {

        if (!paymentDAO.exists(bookingId)) {
            throw new RuntimeException("No payment found");
        }

        paymentDAO.updateStatus(bookingId, PaymentStatus.PAID);
        bookingDAO.updateStatus(bookingId, BookingStatus.PENDING);
    }

    public void submitPayment(int bookingId, double amount, String method) {

        Booking booking = bookingDAO.findById(bookingId);

        if (booking.getStatus() != BookingStatus.WAITING_PAID) {
            throw new RuntimeException("Booking not ready for payment");
        }

        if (paymentDAO.exists(bookingId)) {
            throw new RuntimeException("Payment already submitted");
        }

        paymentDAO.createPayment(bookingId, amount, method);
    }

}