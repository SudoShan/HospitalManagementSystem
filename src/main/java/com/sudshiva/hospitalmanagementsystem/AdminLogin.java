package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AdminLogin extends JFrame {

    private static final Color INDIGO = new Color(75, 0, 130);

    public AdminLogin() {
        setTitle("Admin Login");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);

        // Heading
        JLabel heading = new JLabel("Admin Login", SwingConstants.CENTER);
        heading.setFont(new Font("Serif", Font.BOLD, 24));
        heading.setForeground(INDIGO);
        heading.setBounds(280, 30, 240, 30);
        add(heading);

        // Username Label
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        usernameLabel.setBounds(250, 90, 300, 20);
        add(usernameLabel);

        // Username Field
        JTextField usernameField = new JTextField();
        usernameField.setBounds(250, 115, 300, 35);
        add(usernameField);

        // Password Label
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordLabel.setBounds(250, 165, 300, 20);
        add(passwordLabel);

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
                String username = usernameField.getText().trim();
                String password = new String(passwordField.getPassword());

                if (username.isEmpty() || password.isEmpty()) {
                    showStyledError("Please enter username and password");
                    return;
                }

                try {
                    try (Connection conn = DatabaseUtil.connect()) {
                        String query = "SELECT * FROM admin WHERE username = ? AND password = ?";
                        PreparedStatement stmt = conn.prepareStatement(query);
                        stmt.setString(1, username);
                        stmt.setString(2, password);
                        ResultSet rs = stmt.executeQuery();

                        if (rs.next()) {
                            new AdminDashboard(username);
                            dispose();
                        } else {
                            showStyledError("Invalid username or password");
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

    // 🔧 Styled error dialog
    private void showStyledError(String message) {
        UIManager.put("OptionPane.messageFont", new Font("Arial", Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", new Font("Arial", Font.BOLD, 13));
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("Button.background", INDIGO);
        UIManager.put("Button.foreground", Color.WHITE);

        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        new AdminLogin();
    }
}