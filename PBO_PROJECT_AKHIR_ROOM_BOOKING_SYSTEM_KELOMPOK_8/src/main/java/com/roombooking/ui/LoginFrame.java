package com.roombooking.ui;

import com.roombooking.model.User;
import com.roombooking.model.enums.UserRole;
import com.roombooking.service.UserService;
import com.roombooking.util.Session;

import javax.swing.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private UserService userService = new UserService();

    public LoginFrame() {
        setTitle("Login");
        setSize(300, 250);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        JLabel lblUser = new JLabel("Username");
        lblUser.setBounds(20, 20, 80, 25);
        add(lblUser);

        usernameField = new JTextField();
        usernameField.setBounds(110, 20, 150, 25);
        add(usernameField);

        JLabel lblPass = new JLabel("Password");
        lblPass.setBounds(20, 60, 80, 25);
        add(lblPass);

        passwordField = new JPasswordField();
        passwordField.setBounds(110, 60, 150, 25);
        add(passwordField);

        JButton btnLogin = new JButton("Login");
        btnLogin.setBounds(90, 110, 100, 30);
        add(btnLogin);

        JButton btnRegister = new JButton("Register");
        btnRegister.setBounds(90, 165, 100, 30);
        add(btnRegister);

        btnRegister.addActionListener(e -> {
            dispose();
            new RegisterFrame();
        });

        btnLogin.addActionListener(e -> login());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void login() {
        try {
            User user = userService.login(
                    usernameField.getText(),
                    new String(passwordField.getPassword()));

            Session.setUser(user);
            dispose();

            if (user.getRole() == UserRole.RECEPTIONIST) {
                new ReceptionistDashboard(user);
            } else {
                new CustomerDashboard(user);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}