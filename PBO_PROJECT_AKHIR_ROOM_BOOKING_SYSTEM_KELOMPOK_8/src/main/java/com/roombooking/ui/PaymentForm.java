package com.roombooking.ui;

import com.roombooking.model.Booking;
import com.roombooking.service.PaymentService;

import javax.swing.*;
import java.awt.*;

public class PaymentForm extends JFrame {

    private Booking booking;
    private PaymentService paymentService = new PaymentService();

    private JComboBox<String> cmbMethod;
    private JTextField txtAmount;
    private JButton btnPay;

    public PaymentForm(Booking booking) {
        this.booking = booking;

        setTitle("Payment for Booking #" + booking.getBookingId());
        setSize(400, 300);
        setLayout(new GridLayout(5, 1));

        add(new JLabel("Booking ID: " + booking.getBookingId()));
        add(new JLabel("Status: " + booking.getStatus()));

        cmbMethod = new JComboBox<>(new String[]{"TRANSFER", "CASH"});
        add(cmbMethod);

        txtAmount = new JTextField();
        txtAmount.setBorder(BorderFactory.createTitledBorder("Amount"));
        add(txtAmount);

        btnPay = new JButton("Submit Payment");
        add(btnPay);

        btnPay.addActionListener(e -> submitPayment());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void submitPayment() {
        try {
            double amount = Double.parseDouble(txtAmount.getText());
            String method = cmbMethod.getSelectedItem().toString();

            paymentService.submitPayment(
                    booking.getBookingId(),
                    amount,
                    method
            );

            JOptionPane.showMessageDialog(this,
                    "Payment submitted. Waiting receptionist confirmation.");

            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}