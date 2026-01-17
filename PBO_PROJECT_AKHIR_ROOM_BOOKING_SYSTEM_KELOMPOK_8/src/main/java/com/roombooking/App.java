package com.roombooking;

import javax.swing.SwingUtilities;

import com.roombooking.ui.LoginFrame;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}

