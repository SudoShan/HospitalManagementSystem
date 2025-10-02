package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class VisitorSignIn extends JFrame {

    private JTextField firstNameField, lastNameField, contactField;

    public VisitorSignIn() {
        setTitle("Visitor Sign-In");
        setSize(450, 300);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel firstNameLabel = new JLabel("First Name:");
        firstNameLabel.setBounds(50, 30, 120, 25);
        add(firstNameLabel);

        firstNameField = new JTextField();
        firstNameField.setBounds(170, 30, 200, 25);
        add(firstNameField);

        JLabel lastNameLabel = new JLabel("Last Name:");
        lastNameLabel.setBounds(50, 70, 120, 25);
        add(lastNameLabel);

        lastNameField = new JTextField();
        lastNameField.setBounds(170, 70, 200, 25);
        add(lastNameField);

        JLabel contactLabel = new JLabel("Contact (10 digits):");
        contactLabel.setBounds(50, 110, 120, 25);
        add(contactLabel);

        contactField = new JTextField();
        contactField.setBounds(170, 110, 200, 25);
        add(contactField);

        JButton registerBtn = new JButton("Register");
        registerBtn.setBounds(170, 160, 100, 30);
        ButtonStyler.style(registerBtn);
        add(registerBtn);

        registerBtn.addActionListener(e -> handleSignIn());

        setVisible(true);
    }

    private void handleSignIn() {
        String fname = firstNameField.getText().trim();
        String lname = lastNameField.getText().trim();
        String contact = contactField.getText().trim();

        if (fname.isEmpty() || lname.isEmpty() || contact.length() != 10 || !contact.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Please fill all fields correctly.");
            return;
        }

        try (Connection conn = DatabaseUtil.connect()) {

            // Generate new VisitorID
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT MAX(VisitorID) AS MaxID FROM Visitor");
            int newVisitorID = 1;
            if (rs.next() && rs.getInt("MaxID") != 0) {
                newVisitorID = rs.getInt("MaxID") + 1;
            }

            // Insert into Visitor
            PreparedStatement insertStmt = conn.prepareStatement(
                "INSERT INTO Visitor (VisitorID, First_Name, Last_Name, Contact) VALUES (?, ?, ?, ?)");
            insertStmt.setInt(1, newVisitorID);
            insertStmt.setString(2, fname);
            insertStmt.setString(3, lname);
            insertStmt.setString(4, contact);

            insertStmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Visitor registered successfully! ID: " + newVisitorID);
            dispose();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
