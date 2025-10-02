package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class PatientLogin extends JFrame {

    private static final Color INDIGO = new Color(75, 0, 130);

    public PatientLogin() {
        setTitle("Patient Login");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null); // Absolute positioning

        // Heading
        JLabel heading = new JLabel("Patient Login", SwingConstants.CENTER);
        heading.setFont(new Font("Serif", Font.BOLD, 24));
        heading.setForeground(INDIGO);
        heading.setBounds(280, 30, 240, 30); // Centered
        add(heading);

        // Phone Label
        JLabel phoneLabel = new JLabel("Phone Number:");
        phoneLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        phoneLabel.setBounds(250, 90, 300, 20);
        add(phoneLabel);

        // Phone Field
        JTextField phoneField = new JTextField();
        TextFieldStyler.style(phoneField, "Enter phone number");
        phoneField.setBounds(250, 115, 300, 35);
        add(phoneField);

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
        ButtonStyler.style(loginButton);
        loginButton.setBounds(250, 240, 300, 40);
        add(loginButton);

        // Register Button
        JButton registerButton = new JButton("I have not registered yet");
        registerButton.setFocusPainted(false);
        registerButton.setBorderPainted(false);
        registerButton.setContentAreaFilled(false);
        registerButton.setForeground(INDIGO);
        registerButton.setFont(new Font("Arial", Font.PLAIN, 13));
        registerButton.setBounds(300, 290, 200, 25);
        add(registerButton);

        // Action for login
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String phone = phoneField.getText().trim();
                String password = new String(passwordField.getPassword());
                if (phone.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please enter phone number and password", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try (Connection conn = DatabaseUtil.connect()) {
                    String query = "SELECT * FROM Patient WHERE Phone_no = ? AND Password = ?";
                    PreparedStatement stmt = conn.prepareStatement(query);
                    stmt.setString(1, phone);
                    stmt.setString(2, password);
                    ResultSet rs = stmt.executeQuery();
                    System.out.println("Query executed, checking if record exists...");
                    if (rs.next()) {
                        String patientID = rs.getString("PatientID");
                        JOptionPane.showMessageDialog(null, "Login successful", "Success", JOptionPane.INFORMATION_MESSAGE);
                        new PatientDashboard(patientID);
                        dispose(); // close login window
                    } else {
                        JOptionPane.showMessageDialog(null, "Invalid phone number or password", "Login Failed", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Database error occurred", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        registerButton.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                new PatientSignIn();
                dispose();
            }
        });

        setVisible(true);
    }
}
