package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class AppointmentForm extends JFrame {
    private JComboBox<String> deptCombo;
    private JTextField dateField;
    private JTextArea descriptionArea;
    private final String patientID;
    private Map<String, String> deptNameToId = new HashMap<>();

    public AppointmentForm(String patientID) {
        this.patientID = patientID;

        setTitle("Make an Appointment");
        setSize(400, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel dateLabel = new JLabel("Preferred Date (yyyy-mm-dd):");
        dateField = new JTextField();

        JLabel deptLabel = new JLabel("Select Department:");
        deptCombo = new JComboBox<>();

        JLabel descLabel = new JLabel("Describe the issue:");
        descriptionArea = new JTextArea(5, 20);
        JScrollPane descScroll = new JScrollPane(descriptionArea);

        JButton submitBtn = new JButton("Make Appointment");
        ButtonStyler.style(submitBtn);

        JPanel formPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        formPanel.add(dateLabel);
        formPanel.add(dateField);
        formPanel.add(deptLabel);
        formPanel.add(deptCombo);
        formPanel.add(descLabel);
        formPanel.add(descScroll);
        formPanel.add(submitBtn);

        add(formPanel, BorderLayout.CENTER);

        loadDepartments();

        submitBtn.addActionListener(e -> makeAppointment());

        setVisible(true);
    }

    private void loadDepartments() {
        deptCombo.addItem("I don't know");
        try (Connection conn = DatabaseUtil.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT dept_id, name FROM department")) {

            while (rs.next()) {
                String id = rs.getString("dept_id");
                String name = rs.getString("name");
                deptCombo.addItem(name);
                deptNameToId.put(name, id);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading departments: " + ex.getMessage());
        }
    }

    private void makeAppointment() {
        String selectedDept = (String) deptCombo.getSelectedItem();
        String deptID = "I don't know".equals(selectedDept) ? null : deptNameToId.get(selectedDept);
        String dateStr = dateField.getText().trim();
        String description = descriptionArea.getText().trim();

        if (dateStr.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter all required fields.");
            return;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            sdf.setLenient(false);
            java.util.Date inputDate = sdf.parse(dateStr);
            java.util.Date today = sdf.parse(sdf.format(new java.util.Date()));

            if (inputDate.before(today)) {
                JOptionPane.showMessageDialog(this, "Please select today or a future date.");
                return;
            }

            java.sql.Date sqlDate = new java.sql.Date(inputDate.getTime());

            String appointmentID = generateAppointmentID();

            try (Connection conn = DatabaseUtil.connect();
                 PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO Appointment (AppointmentID, PatientID, DeptID, ApptDateTime, Status, Description) VALUES (?, ?, ?, ?, 'Waiting', ?)")
            ) {
                stmt.setString(1, appointmentID);
                stmt.setString(2, patientID);
                if (deptID != null) stmt.setString(3, deptID);
                else stmt.setNull(3, Types.VARCHAR);
                stmt.setDate(4, sqlDate);
                stmt.setString(5, description);

                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Appointment created with ID: " + appointmentID);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to create appointment.");
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private String generateAppointmentID() {
        Random rand = new Random();
        return "A" + String.format("%05d", rand.nextInt(100000));
    }
}