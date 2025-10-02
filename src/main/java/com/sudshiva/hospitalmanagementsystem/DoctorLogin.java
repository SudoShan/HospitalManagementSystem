package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class DoctorLogin extends JFrame {

    private static final Color INDIGO = new Color(75, 0, 130);

    public DoctorLogin() {
        setTitle("Doctor Login");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);

        // Heading
        JLabel heading = new JLabel("Doctor Login", SwingConstants.CENTER);
        heading.setFont(new Font("Serif", Font.BOLD, 24));
        heading.setForeground(INDIGO);
        heading.setBounds(280, 30, 240, 30);
        add(heading);

        // Doctor ID Label
        JLabel idLabel = new JLabel("Doctor ID:");
        idLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        idLabel.setBounds(250, 90, 300, 20);
        add(idLabel);

        // Doctor ID Field
        JTextField idField = new JTextField();
        idField.setBounds(250, 115, 300, 35);
        add(idField);

        // Password Label
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        passLabel.setBounds(250, 165, 300, 20);
        add(passLabel);

        // Password Field
        JPasswordField passwordField = new JPasswordField();
        passwordField.setBounds(250, 190, 300, 35);
        add(passwordField);

        // Login Button
        JButton loginButton = new JButton("Login");
        loginButton.setBackground(INDIGO);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setFont(new Font("Arial", Font.BOLD, 16));
        loginButton.setBounds(250, 240, 300, 40);
        add(loginButton);

        // Login Action
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String idText = idField.getText().trim();
                String password = new String(passwordField.getPassword());

                if (idText.isEmpty() || password.isEmpty()) {
                    showStyledError("Please enter Doctor ID and password");
                    return;
                }

                try {
                    String doctorId = idText;

                    try (Connection conn = DatabaseUtil.connect()) {
                        String query = "SELECT * FROM doctor WHERE doctor_id = ? AND password = ?";
                        PreparedStatement stmt = conn.prepareStatement(query);
                        stmt.setString(1, doctorId);
                        stmt.setString(2, password);
                        ResultSet rs = stmt.executeQuery();

                        if (rs.next()) {
                            new DoctorDashboard(doctorId);
                            dispose();
                        } else {
                            showStyledError("Invalid Doctor ID or password");
                        }
                    }

                } catch (SQLException ex) {
                    ex.printStackTrace();
                    showStyledError("Database error occurred");
                }
            }
        });

        setVisible(true);
    }

    // 🔧 Custom-styled error dialog
    private void showStyledError(String message) {
        UIManager.put("OptionPane.messageFont", new Font("Arial", Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", new Font("Arial", Font.BOLD, 13));
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("Button.background", INDIGO);
        UIManager.put("Button.foreground", Color.WHITE);

        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}