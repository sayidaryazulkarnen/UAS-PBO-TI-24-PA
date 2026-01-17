package com.roombooking.ui;

import com.roombooking.model.Room;
import com.roombooking.model.User;
import com.roombooking.service.BookingService;
import com.roombooking.service.RoomService;

import javax.swing.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;
import java.util.Calendar;

public class BookingForm extends JFrame {

    private User user;
    private RoomService roomService = new RoomService();
    private BookingService bookingService = new BookingService();

    private JList<Room> roomList;
    private DefaultListModel<Room> roomModel = new DefaultListModel<>();

    private JSpinner checkInSpinner;
    private JSpinner checkOutSpinner;

    private JButton btnSearch;
    private JButton btnSubmit;
    private JButton btnBack;

    public BookingForm(User user) {
        this.user = user;

        setTitle("Booking Room");
        setSize(500, 450);
        setLayout(null);

        Date today = new Date();

        JLabel lblIn = new JLabel("Check-in (YYYY-MM-DD)");
        lblIn.setBounds(20, 20, 200, 25);
        add(lblIn);

        SpinnerDateModel inModel = new SpinnerDateModel(today, null, null, Calendar.DAY_OF_MONTH);
        checkInSpinner = new JSpinner(inModel);
        checkInSpinner.setEditor(new JSpinner.DateEditor(checkInSpinner, "yyyy-MM-dd"));
        checkInSpinner.setBounds(220, 20, 200, 25);
        add(checkInSpinner);

        JLabel lblOut = new JLabel("Check-out (YYYY-MM-DD)");
        lblOut.setBounds(20, 60, 200, 25);
        add(lblOut);

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 1);

        SpinnerDateModel outModel = new SpinnerDateModel(cal.getTime(), null, null, Calendar.DAY_OF_MONTH);
        checkOutSpinner = new JSpinner(outModel);
        checkOutSpinner.setEditor(new JSpinner.DateEditor(checkOutSpinner, "yyyy-MM-dd"));
        checkOutSpinner.setBounds(220, 60, 200, 25);
        add(checkOutSpinner);

        btnSearch = new JButton("Search Available Rooms");
        btnSearch.setBounds(140, 100, 220, 30);
        add(btnSearch);

        roomList = new JList<>(roomModel);
        roomList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        JScrollPane sp = new JScrollPane(roomList);
        sp.setBounds(20, 150, 440, 150);
        add(sp);

        btnSubmit = new JButton("Submit Booking");
        btnSubmit.setBounds(150, 320, 200, 40);
        add(btnSubmit);

        btnBack = new JButton("Back");
        btnBack.setBounds(20, 320, 100, 40);
        add(btnBack);

        btnSearch.addActionListener(e -> loadAvailableRooms());
        btnSubmit.addActionListener(e -> submitBooking());
        btnBack.addActionListener(e -> {
            new CustomerDashboard(user);
            dispose();
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadAvailableRooms() {
        try {
            Date in = (Date) checkInSpinner.getValue();
            Date out = (Date) checkOutSpinner.getValue();

            LocalDate checkIn = in.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
            LocalDate checkOut = out.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();

            if (!checkOut.isAfter(checkIn)) {
                JOptionPane.showMessageDialog(this, "Check-out must be after check-in");
                return;
            }

            List<Room> available = roomService.getAvailableRooms(checkIn, checkOut);

            roomModel.clear();

            if (available.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No rooms available for selected date");
                return;
            }

            for (Room r : available) {
                roomModel.addElement(r);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void submitBooking() {
        try {
            if (roomList.getSelectedValuesList().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select at least one room");
                return;
            }

            List<Integer> roomIds = new ArrayList<>();
            for (Room r : roomList.getSelectedValuesList()) {
                roomIds.add(r.getRoomId());
            }

            Date in = (Date) checkInSpinner.getValue();
            Date out = (Date) checkOutSpinner.getValue();

            LocalDate checkIn = in.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
            LocalDate checkOut = out.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();

            bookingService.createBooking(
                    user.getUserId(),
                    checkIn,
                    checkOut,
                    roomIds);

            JOptionPane.showMessageDialog(this, "Booking created (WAITING PAID)");

            new CustomerDashboard(user);
            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}