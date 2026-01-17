package com.roombooking.ui;

import com.roombooking.model.Booking;
import com.roombooking.model.User;
import com.roombooking.service.BookingService;
import com.roombooking.service.PaymentService;
import com.roombooking.util.Session;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

public class ReceptionistDashboard extends JFrame {

    private BookingService bookingService = new BookingService();
    private DefaultListModel<Booking> bookingModel = new DefaultListModel<>();
    private JList<Booking> bookingList = new JList<>(bookingModel);
    private PaymentService paymentService = new PaymentService();

    public ReceptionistDashboard(User user) {
        setTitle("Receptionist Dashboard");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ===== Header =====
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.add(new JLabel("Logged in as: " + user.getName()));
        add(header, BorderLayout.NORTH);

        // ===== Center (List) =====
        add(new JScrollPane(bookingList), BorderLayout.CENTER);

        // ===== Bottom (Buttons) =====
        JPanel bottom = new JPanel(new FlowLayout());

        JButton approve = new JButton("Approve");
        JButton reject = new JButton("Reject");
        JButton logout = new JButton("Logout");
        JButton confirmPayment = new JButton("Confirm Payment");

        bottom.add(confirmPayment);
        bottom.add(approve);
        bottom.add(reject);
        bottom.add(logout);

        add(bottom, BorderLayout.SOUTH);

        // ===== Load Data =====
        loadBookings();

        // ===== Events =====
        approve.addActionListener(e -> {
            Booking b = bookingList.getSelectedValue();
            if (b == null) {
                JOptionPane.showMessageDialog(this, "Select booking first");
                return;
            }
            bookingService.approveBooking(b.getBookingId(), user.getUserId());
            loadBookings(); // 🔥 Refresh list
        });

        reject.addActionListener(e -> {
            Booking b = bookingList.getSelectedValue();
            if (b == null)
                return;
            bookingService.rejectBooking(b.getBookingId());
            loadBookings(); // 🔥 Refresh list
        });

        confirmPayment.addActionListener(e -> {
            Booking b = bookingList.getSelectedValue();
            if (b == null) {
                JOptionPane.showMessageDialog(this, "Select booking first");
                return;
            }

            try {
                paymentService.confirmPayment(b.getBookingId());
                JOptionPane.showMessageDialog(this, "Payment confirmed");
                loadBookings();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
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

    private void loadBookings() {
        bookingModel.clear();
        for (Booking b : bookingService.getBookingsForReceptionist()) {
            bookingModel.addElement(b);
        }
    }
}
