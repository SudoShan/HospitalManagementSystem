package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class PatientAppointments extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private final String patientID;

    public PatientAppointments(String patientID) {
        this.patientID = patientID;
        setTitle("My Appointments");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        model = new DefaultTableModel(new String[]{
            "Appointment ID", "Department", "Doctor", "Date", "Time", "Status", "Description"
        }, 0);

        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton deleteBtn = new JButton("Delete Selected Appointment");
        ButtonStyler.style(deleteBtn);

        deleteBtn.addActionListener(e -> deleteSelectedAppointment());

        loadAppointments();

        setLayout(new BorderLayout(10, 10));
        add(scrollPane, BorderLayout.CENTER);
        add(deleteBtn, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void loadAppointments() {
        try (Connection conn = DatabaseUtil.connect();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT a.AppointmentID, d.name AS Department, " +
                 "a.DoctorID, doc.first_name AS DocFirst, doc.last_name AS DocLast, " +
                 "a.ApptDateTime, a.Status, a.Description " +
                 "FROM Appointment a " +
                 "LEFT JOIN Department d ON a.DeptID = d.dept_id " +
                 "LEFT JOIN Doctor doc ON a.DoctorID = doc.doctor_id " +
                 "WHERE a.PatientID = ? ORDER BY a.ApptDateTime")
        ) {
            stmt.setString(1, patientID);
            ResultSet rs = stmt.executeQuery();

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");

            while (rs.next()) {
                String apptId = rs.getString("AppointmentID");
                String dept = rs.getString("Department") != null ? rs.getString("Department") : "TBD";

                String doctorID = rs.getString("DoctorID");
                String docFirst = rs.getString("DocFirst");
                String docLast = rs.getString("DocLast");

                String doctor = (doctorID != null && docFirst != null && docLast != null)
                        ? docFirst + " " + docLast
                        : "TBD";

                Timestamp apptDateTime = rs.getTimestamp("ApptDateTime");

                String date = "TBD", time = "TBD";
                if (apptDateTime != null) {
                    date = dateFormat.format(apptDateTime);
                    boolean isMidnight = apptDateTime.toLocalDateTime().toLocalTime().equals(java.time.LocalTime.MIDNIGHT);
                    time = isMidnight ? "TBD" : timeFormat.format(apptDateTime);
                }

                String status = rs.getString("Status") != null ? rs.getString("Status") : "TBD";
                String description = rs.getString("Description") != null ? rs.getString("Description") : "TBD";

                model.addRow(new Object[]{apptId, dept, doctor, date, time, status, description});
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading appointments: " + e.getMessage());
        }
    }

    private void deleteSelectedAppointment() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appointment to delete.");
            return;
        }

        String appointmentID = (String) model.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete appointment ID " + appointmentID + "?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseUtil.connect();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM Appointment WHERE AppointmentID = ?")) {
                stmt.setString(1, appointmentID);
                int rows = stmt.executeUpdate();

                if (rows > 0) {
                    model.removeRow(selectedRow);
                    JOptionPane.showMessageDialog(this, "Appointment deleted successfully.");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete appointment.");
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error deleting appointment: " + e.getMessage());
            }
        }
    }
}
