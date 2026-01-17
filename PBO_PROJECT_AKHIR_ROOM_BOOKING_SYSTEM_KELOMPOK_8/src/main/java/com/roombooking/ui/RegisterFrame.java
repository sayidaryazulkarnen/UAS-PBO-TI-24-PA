package com.roombooking.ui;

import com.roombooking.service.UserService;

import javax.swing.*;

public class RegisterFrame extends JFrame {

    private JTextField txtEmail;
    private JTextField txtName;
    private JTextField txtPhone;
    private UserService userService = new UserService();

    public RegisterFrame() {
        setTitle("Register");
        setSize(350, 280);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        JLabel lblEmail = new JLabel("Email");
        lblEmail.setBounds(20, 20, 100, 25);
        add(lblEmail);

        txtEmail = new JTextField();
        txtEmail.setBounds(130, 20, 170, 25);
        add(txtEmail);

        JLabel lblName = new JLabel("Name");
        lblName.setBounds(20, 60, 100, 25);
        add(lblName);

        txtName = new JTextField();
        txtName.setBounds(130, 60, 170, 25);
        add(txtName);

        JLabel lblPhone = new JLabel("Phone");
        lblPhone.setBounds(20, 100, 100, 25);
        add(lblPhone);

        txtPhone = new JTextField();
        txtPhone.setBounds(130, 100, 170, 25);
        add(txtPhone);

        JButton btnRegister = new JButton("Register");
        btnRegister.setBounds(60, 160, 100, 30);
        add(btnRegister);

        JButton btnLogin = new JButton("Back");
        btnLogin.setBounds(180, 160, 100, 30);
        add(btnLogin);

        btnRegister.addActionListener(e -> register());
        btnLogin.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void register() {
        try {
            userService.registerAutoPassword(
                    txtEmail.getText(),
                    txtName.getText(),
                    txtPhone.getText());

            String password = txtName.getText().substring(0, 4).toLowerCase() +
                    txtPhone.getText().substring(txtPhone.getText().length() - 4);

            JOptionPane.showMessageDialog(this,
                    "Register success!\n\nYour password:\n" + password);

            dispose();
            new LoginFrame();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
