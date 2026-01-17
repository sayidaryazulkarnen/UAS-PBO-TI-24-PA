package com.roombooking.ui;

import com.roombooking.model.User;
import com.roombooking.model.enums.BookingStatus;
import com.roombooking.model.Booking;
import com.roombooking.service.BookingService;
import com.roombooking.service.PaymentService;
import com.roombooking.util.Session;

import javax.swing.*;
import java.awt.BorderLayout;

public class CustomerDashboard extends JFrame {

    private BookingService bookingService = new BookingService();
    private DefaultListModel<Booking> bookingModel = new DefaultListModel<>();
    private JList<Booking> bookingList = new JList<>(bookingModel);
    private PaymentService paymentService = new PaymentService();

    public CustomerDashboard(User user) {
        setTitle("Customer Dashboard");
        setSize(800, 500);
        setLayout(new BorderLayout());

        add(new JLabel("Welcome, " + user.getName()), BorderLayout.NORTH);
        add(new JScrollPane(bookingList), BorderLayout.CENTER);

        JButton refresh = new JButton("Refresh");
        JButton booking = new JButton("Booking");
        JButton pay = new JButton("Pay");
        JButton logout = new JButton("Logout");
        JButton cancel = new JButton("Cancel Booking");
        JButton delete = new JButton("Delete History");

        JPanel bottom = new JPanel();
        bottom.add(refresh);
        bottom.add(booking);
        bottom.add(pay);
        bottom.add(logout);
        bottom.add(cancel);
        bottom.add(delete);

        add(bottom, BorderLayout.SOUTH);

        loadBookings(user.getUserId());

        refresh.addActionListener(e -> loadBookings(user.getUserId()));
        booking.addActionListener(e -> {
            dispose();
            new BookingForm(user);
        });
        pay.addActionListener(e -> {
            Booking b = bookingList.getSelectedValue();

            if (b == null) {
                JOptionPane.showMessageDialog(this, "Select booking first");
                return;
            }

            if (b.getStatus() != BookingStatus.WAITING_PAID) {
                JOptionPane.showMessageDialog(this, "Booking is not waiting for payment");
                return;
            }

            String[] options = { "TRANSFER", "CASH" };
            String method = (String) JOptionPane.showInputDialog(
                    this,
                    "Choose payment method",
                    "Payment",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]);

            if (method == null)
                return;

            try {
                paymentService.submitPayment(b.getBookingId(), b.getTotalPrice(), method);
                JOptionPane.showMessageDialog(this, "Payment submitted, waiting for confirmation");
                loadBookings(user.getUserId());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        cancel.addActionListener(e -> {
            Booking b = bookingList.getSelectedValue();
            if (b == null) {
                JOptionPane.showMessageDialog(this, "Select booking first");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Cancel booking?\nPaid booking will NOT be refunded!",
                    "Confirm",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    bookingService.cancelBooking(b.getBookingId(), user.getUserId());
                    loadBookings(user.getUserId());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            }
        });

        delete.addActionListener(e -> {
            Booking b = bookingList.getSelectedValue();

            if (b == null) {
                JOptionPane.showMessageDialog(this, "Select booking first");
                return;
            }

            // VALIDASI STATUS
            if (b.getStatus() != BookingStatus.REJECTED &&
                    b.getStatus() != BookingStatus.CANCELLED) {

                JOptionPane.showMessageDialog(
                        this,
                        "Only REJECTED or CANCELLED bookings can be deleted");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Delete this booking history?\nThis action cannot be undone!",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    bookingService.deleteBooking(b.getBookingId(), user.getUserId());
                    loadBookings(user.getUserId());
                    JOptionPane.showMessageDialog(this, "Booking history deleted");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            }
        });

        logout.addActionListener(e -> {
            dispose();
            Session.clear();
            new LoginFrame();
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadBookings(int userId) {
        bookingModel.clear();
        for (Booking b : bookingService.getBookingsByUser(userId)) {
            bookingModel.addElement(b);
        }
    }
}