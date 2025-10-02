package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Random;

public class PatientSignIn extends JFrame {

    private static final Color INDIGO = new Color(75, 0, 130);
    private JTextField patientIDField;

    public PatientSignIn() {
        setTitle("Patient Registration");
        setSize(900, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);

        // Heading
        JLabel heading = new JLabel("Patient Registration", SwingConstants.CENTER);
        heading.setFont(new Font("Serif", Font.BOLD, 26));
        heading.setForeground(INDIGO);
        heading.setBounds(250, 10, 400, 30);
        add(heading);

        JLabel subheading = new JLabel("Get access to world class medical facilities at your fingertips", SwingConstants.CENTER);
        subheading.setFont(new Font("Arial", Font.ITALIC, 14));
        subheading.setBounds(200, 40, 500, 20);
        add(subheading);

        // Labels
        String[] labels = {
            "Patient ID", "First Name", "Last Name", "Gender", "Date of Birth (YYYY-MM-DD)",
            "Blood Type", "Type", "Door No", "Street", "Area", "City",
            "Email", "Password", "Phone Number"
        };

        // Field declarations
        JTextField[] textFields = new JTextField[labels.length];
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"M", "F", "O"});
        JComboBox<String> bloodBox = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Inpatient", "Outpatient", "Emergency"});

        for (int i = 0; i < labels.length; i++) {
            JLabel label = new JLabel(labels[i] + ":");
            label.setBounds(150, 80 + (i * 35), 180, 25);
            add(label);

            if (labels[i].equals("Gender")) {
                genderBox.setBounds(340, 80 + (i * 35), 350, 25);
                add(genderBox);
            } else if (labels[i].equals("Blood Type")) {
                bloodBox.setBounds(340, 80 + (i * 35), 350, 25);
                add(bloodBox);
            } else if (labels[i].equals("Type")) {
                typeBox.setBounds(340, 80 + (i * 35), 350, 25);
                add(typeBox);
            } else if (labels[i].equals("Password")) {
                textFields[i] = new JPasswordField();
                textFields[i].setBounds(340, 80 + (i * 35), 350, 25);
                add(textFields[i]);
            } else {
                textFields[i] = new JTextField();
                textFields[i].setBounds(340, 80 + (i * 35), 350, 25);
                add(textFields[i]);
            }
        }

        // Auto-generate Patient ID
        patientIDField = textFields[0];
        patientIDField.setText(generateUniquePatientID());
        patientIDField.setEditable(false);

        // Submit Button
        JButton submitBtn = new JButton("Register");
        submitBtn.setBounds(340, 600, 150, 35);
        ButtonStyler.style(submitBtn);
        add(submitBtn);

        // Action Listener
        submitBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try (Connection conn = DatabaseUtil.connect()) {
                    String sql = "INSERT INTO Patient (PatientID, First_Name, Last_Name, Gender, DOB, Blood_Type, Type, Door_No, Street, Area, City, Email, Password, Phone_No) " +
                                 "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

                    PreparedStatement stmt = conn.prepareStatement(sql);

                    // Validation
                    for (int i = 1; i < textFields.length; i++) {
                        if (textFields[i] != null && textFields[i].getText().trim().isEmpty()) {
                            JOptionPane.showMessageDialog(null, "Please fill in all fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                    }

                    // Set values
                    stmt.setString(1, patientIDField.getText().trim());
                    stmt.setString(2, textFields[1].getText().trim());
                    stmt.setString(3, textFields[2].getText().trim());
                    stmt.setString(4, (String) genderBox.getSelectedItem());
                    stmt.setDate(5, Date.valueOf(textFields[4].getText().trim())); // DOB
                    stmt.setString(6, (String) bloodBox.getSelectedItem());
                    stmt.setString(7, (String) typeBox.getSelectedItem());
                    stmt.setString(8, textFields[7].getText().trim());
                    stmt.setString(9, textFields[8].getText().trim());
                    stmt.setString(10, textFields[9].getText().trim());
                    stmt.setString(11, textFields[10].getText().trim());
                    stmt.setString(12, textFields[11].getText().trim());
                    stmt.setString(13, textFields[12].getText().trim());
                    stmt.setString(14, textFields[13].getText().trim());

                    int result = stmt.executeUpdate();

                    if (result > 0) {
                        JOptionPane.showMessageDialog(null, "Registration successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(null, "Registration failed.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLIntegrityConstraintViolationException ex) {
                    JOptionPane.showMessageDialog(null, "Email or Patient ID already exists.", "Duplicate Entry", JOptionPane.ERROR_MESSAGE);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(null, "Invalid date format. Use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        setVisible(true);
    }

    private String generateUniquePatientID() {
        Random random = new Random();
        String id = "";
        boolean isUnique = false;

        try (Connection conn = DatabaseUtil.connect()) {
            while (!isUnique) {
                id = "P" + String.format("%05d", random.nextInt(100000));
                PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Patient WHERE PatientID = ?");
                ps.setString(1, id);
                ResultSet rs = ps.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    isUnique = true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return id;
    }
}
