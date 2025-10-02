package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class VisitorLogin extends JFrame {

    private JTextField phoneField, patientIdField, relationField;

    public VisitorLogin() {
        setTitle("Visitor Login");
        setSize(500, 300);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel phoneLabel = new JLabel("Visitor Phone:");
        phoneLabel.setBounds(50, 30, 120, 25);
        add(phoneLabel);

        phoneField = new JTextField();
        phoneField.setBounds(180, 30, 200, 25);
        add(phoneField);

        JLabel patientLabel = new JLabel("Patient ID:");
        patientLabel.setBounds(50, 70, 120, 25);
        add(patientLabel);

        patientIdField = new JTextField();
        patientIdField.setBounds(180, 70, 200, 25);
        add(patientIdField);

        JLabel relationLabel = new JLabel("Relationship:");
        relationLabel.setBounds(50, 110, 120, 25);
        add(relationLabel);

        relationField = new JTextField();
        relationField.setBounds(180, 110, 200, 25);
        add(relationField);

        JButton loginBtn = new JButton("Submit");
        loginBtn.setBounds(180, 160, 100, 30);
        ButtonStyler.style(loginBtn);
        add(loginBtn);

        loginBtn.addActionListener(e -> handleVisitorLogin());

        setVisible(true);
    }

    private void handleVisitorLogin() {
        String phone = phoneField.getText().trim();
        String patientId = patientIdField.getText().trim();
        String relation = relationField.getText().trim();

        if (phone.isEmpty() || patientId.isEmpty() || relation.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        try (Connection conn = DatabaseUtil.connect()) {

            // Check if visitor exists
            PreparedStatement visitorStmt = conn.prepareStatement(
                "SELECT VisitorID FROM Visitor WHERE Contact = ?");
            visitorStmt.setString(1, phone);
            ResultSet rs = visitorStmt.executeQuery();

            if (rs.next()) {
                int visitorId = rs.getInt("VisitorID");

                // Insert into Patient_Visitor_Relationship if not exists
                PreparedStatement relCheck = conn.prepareStatement(
                    "SELECT * FROM Patient_Visitor_Relationship WHERE PatientID = ? AND VisitorID = ?");
                relCheck.setString(1, patientId);
                relCheck.setInt(2, visitorId);
                ResultSet relRS = relCheck.executeQuery();

                if (!relRS.next()) {
                    PreparedStatement insertRel = conn.prepareStatement(
                        "INSERT INTO Patient_Visitor_Relationship (PatientID, VisitorID, Relationship) VALUES (?, ?, ?)");
                    insertRel.setString(1, patientId);
                    insertRel.setInt(2, visitorId);
                    insertRel.setString(3, relation);
                    insertRel.executeUpdate();
                }

                // Insert into Visited_By
                PreparedStatement visitStmt = conn.prepareStatement(
                    "INSERT INTO Visited_By (PatientID, VisitorID, Visit_Date, Visit_Time) VALUES (?, ?, ?, ?)");
                visitStmt.setString(1, patientId);
                visitStmt.setInt(2, visitorId);
                visitStmt.setDate(3, Date.valueOf(LocalDate.now()));
                visitStmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                visitStmt.executeUpdate();
                
                new Login();

            } else {
                // Open VisitorSignIn
                JOptionPane.showMessageDialog(this, "Visitor not found. Redirecting to registration.");
                new VisitorSignIn();
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }
}
