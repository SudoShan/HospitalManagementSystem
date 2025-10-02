package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalTime;

public class ManageAppointments extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JButton pendingBtn, confirmedBtn, previousBtn;
    private String currentView = "Waiting";  

    public ManageAppointments() {
        setTitle("Manage Appointments");
        setSize(1000, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        model = new DefaultTableModel(new String[]{
                "Appointment ID", "Patient ID", "Date", "Time", "Department", "Doctor", "Description"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        pendingBtn = new JButton("Pending Appointments");
        confirmedBtn = new JButton("Confirmed Appointments");
        previousBtn = new JButton("Previous Appointments");
        ButtonStyler.style(pendingBtn);
        ButtonStyler.style(confirmedBtn);
        ButtonStyler.style(previousBtn);

        JPanel topPanel = new JPanel();
        topPanel.add(pendingBtn);
        topPanel.add(confirmedBtn);
        topPanel.add(previousBtn);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        loadAppointmentsByStatus("Waiting", true);
        updateButtonStyles(pendingBtn);
        currentView = "Waiting";

        pendingBtn.addActionListener(e -> {
            loadAppointmentsByStatus("Waiting", true);
            updateButtonStyles(pendingBtn);
            currentView = "Waiting";
        });

        confirmedBtn.addActionListener(e -> {
            loadAppointmentsByStatus("Confirmed", true);
            updateButtonStyles(confirmedBtn);
            currentView = "Confirmed";
        });

        previousBtn.addActionListener(e -> {
            loadAppointmentsByStatus("PaymentPending','Discharged", false);
            updateButtonStyles(previousBtn);
            currentView = "Previous";
        });

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.isEnabled()) {
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        String appointmentID = (String) model.getValueAt(row, 0);
                        String date = (String) model.getValueAt(row, 2);
                        String time = (String) model.getValueAt(row, 3);
                        Timestamp apptTime = null;

                        if (!"TBD".equalsIgnoreCase(time)) {
                            try {
                                apptTime = Timestamp.valueOf(date + " " + time);
                            } catch (IllegalArgumentException ex) {
                                apptTime = null;
                            }
                        }

                        if (currentView.equals("Waiting")) {
                            new AssignDoctorDepartment(appointmentID, date, apptTime);
                        } else if (currentView.equals("Confirmed")) {
                            new EditConfirmedAppointment(appointmentID, date, apptTime, true);
                            dispose();
                        }
                    }
                }
            }
        });

        setVisible(true);
    }

    private void loadAppointmentsByStatus(String status, boolean editable) {
        model.setRowCount(0);
        table.setEnabled(editable);
        try (Connection conn = DatabaseUtil.connect();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT a.AppointmentID, a.PatientID, a.ApptDateTime, a.Description, " +
                             "d.name AS DeptName, doc.first_name || ' ' || doc.last_name AS DoctorName " +
                             "FROM Appointment a " +
                             "LEFT JOIN Department d ON a.DeptID = d.dept_id " +
                             "LEFT JOIN Doctor doc ON a.DoctorID = doc.doctor_id " +
                             "WHERE a.Status IN ('" + status + "') ORDER BY a.ApptDateTime")
        ) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String apptId = rs.getString("AppointmentID");
                String patientId = rs.getString("PatientID");
                Timestamp apptDateTime = rs.getTimestamp("ApptDateTime");

                String dateStr = apptDateTime.toLocalDateTime().toLocalDate().toString();
                String timeStr = apptDateTime.toLocalDateTime().toLocalTime().equals(LocalTime.MIDNIGHT)
                        ? "TBD" : apptDateTime.toLocalDateTime().toLocalTime().toString();

                String dept = rs.getString("DeptName") != null ? rs.getString("DeptName") : "TBD";
                String doctor = rs.getString("DoctorName") != null ? rs.getString("DoctorName") : "TBD";
                String desc = rs.getString("Description") != null ? rs.getString("Description") : "";

                model.addRow(new Object[]{apptId, patientId, dateStr, timeStr, dept, doctor, desc});
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load appointments: " + e.getMessage());
        }
    }

    private void updateButtonStyles(JButton activeBtn) {
        JButton[] buttons = {pendingBtn, confirmedBtn, previousBtn};
        for (JButton btn : buttons) {
            ButtonStyler.style(btn);  // Apply base styling

            if (btn == activeBtn) {
                btn.setBackground(Color.BLUE);
                btn.setForeground(Color.WHITE);
            }
        }
    }
}
class AssignDoctorDepartment extends JFrame {
    private JComboBox<String> departmentDropdown;
    private JComboBox<String> doctorDropdown;
    private JTextField timeField;
    private JButton loadDoctorsBtn, confirmBtn;
    private final String apptId;
    private final String apptDate;
    private Timestamp selectedTimestamp;

    public AssignDoctorDepartment(String apptId, String apptDate, Timestamp apptTime) {
        this.apptId = apptId;
        this.apptDate = apptDate;

        setTitle("Assign Doctor and Department");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        departmentDropdown = new JComboBox<>();
        doctorDropdown = new JComboBox<>();
        doctorDropdown.setEnabled(false);
        timeField = new JTextField(); // default wider size
        loadDoctorsBtn = new JButton("Load Available Doctors");
        confirmBtn = new JButton("Confirm Appointment");

        ButtonStyler.style(loadDoctorsBtn);
        ButtonStyler.style(confirmBtn);

        loadDepartments();

        int row = 0;

        // Row 0: Title Label (optional, or just frame title)
        // Row 1: Department label
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        add(new JLabel("Select Department:"), gbc);

        // Row 2: Department dropdown
        gbc.gridy = row++;
        add(departmentDropdown, gbc);

        // Row 3: Time Label
        gbc.gridy = row++;
        add(new JLabel("Enter Time (HH:MM:SS):"), gbc);

        // Row 4: Time Field (full width)
        gbc.gridy = row++;
        add(timeField, gbc);

        // Row 5: Load doctors button
        gbc.gridy = row++;
        add(loadDoctorsBtn, gbc);

        // Row 6: Doctor label
        gbc.gridy = row++;
        add(new JLabel("Select Doctor:"), gbc);

        // Row 7: Doctor dropdown
        gbc.gridy = row++;
        add(doctorDropdown, gbc);

        // Row 8: Confirm button (full width)
        gbc.gridy = row++;
        add(confirmBtn, gbc);

        loadDoctorsBtn.addActionListener(e -> {
            String timeText = timeField.getText().trim();
            if (!timeText.matches("\\d{2}:\\d{2}:\\d{2}")) {
                JOptionPane.showMessageDialog(this, "Enter time in HH:MM:SS format.");
                return;
            }

            try {
                selectedTimestamp = Timestamp.valueOf(apptDate + " " + timeText);
                loadAvailableDoctors(selectedTimestamp);
                doctorDropdown.setEnabled(true);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, "Invalid time format.");
            }
        });

        confirmBtn.addActionListener(e -> assign());

        setVisible(true);
    }

    private void loadDepartments() {
        try (Connection conn = DatabaseUtil.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT dept_id, name FROM Department")) {
            while (rs.next()) {
                departmentDropdown.addItem(rs.getString("dept_id") + ": " + rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadAvailableDoctors(Timestamp time) {
        doctorDropdown.removeAllItems();

        String selectedDept = (String) departmentDropdown.getSelectedItem();
        if (selectedDept == null) return;

        String deptID = selectedDept.split(":")[0];

        try (Connection conn = DatabaseUtil.connect();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT doctor_id, first_name, last_name FROM doctor " +
                     "WHERE dept_id = ? AND doctor_id NOT IN " +
                     "(SELECT DoctorID FROM Appointment WHERE ApptDateTime = ? AND DoctorID IS NOT NULL)"
             )) {
            stmt.setString(1, deptID);
            stmt.setTimestamp(2, time);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String id = rs.getString("doctor_id");
                String name = rs.getString("first_name") + " " + rs.getString("last_name");
                doctorDropdown.addItem(id + ": " + name);
            }
            if (doctorDropdown.getItemCount() == 0) {
                doctorDropdown.addItem("No doctors available");
                doctorDropdown.setEnabled(false);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void assign() {
        if (selectedTimestamp == null) {
            JOptionPane.showMessageDialog(this, "Please enter time and load doctors first.");
            return;
        }

        if (doctorDropdown.getSelectedItem() == null || doctorDropdown.getSelectedItem().toString().startsWith("No")) {
            JOptionPane.showMessageDialog(this, "Please select a valid doctor.");
            return;
        }

        String deptID = departmentDropdown.getSelectedItem().toString().split(":")[0];
        String doctorID = doctorDropdown.getSelectedItem().toString().split(":")[0];

        try (Connection conn = DatabaseUtil.connect();
             PreparedStatement stmt = conn.prepareStatement(
                     "UPDATE Appointment SET DeptID = ?, DoctorID = ?, ApptDateTime = ?, Status = 'Confirmed' WHERE AppointmentID = ?")
        ) {
            stmt.setString(1, deptID);
            stmt.setString(2, doctorID);
            stmt.setTimestamp(3, selectedTimestamp);
            stmt.setString(4, apptId);

            int updated = stmt.executeUpdate();
            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "Appointment confirmed.");
                dispose();
                new ManageAppointments();
            } else {
                JOptionPane.showMessageDialog(this, "Update failed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}

class EditConfirmedAppointment extends JFrame {
    public EditConfirmedAppointment(String appointmentId, String date, Timestamp apptTime, boolean fromManageAppointments) {
        setTitle("Assign Doctor and Department");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JComboBox<String> deptBox = new JComboBox<>();
        JComboBox<String> doctorBox = new JComboBox<>();
        JButton assignBtn = new JButton("Assign");
        ButtonStyler.style(assignBtn);

        try (Connection conn = DatabaseUtil.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT name FROM Department")) {
            while (rs.next()) {
                deptBox.addItem(rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        deptBox.addActionListener(e -> {
            doctorBox.removeAllItems();
            try (Connection conn = DatabaseUtil.connect();
                 PreparedStatement stmt = conn.prepareStatement(
                         "SELECT first_name || ' ' || last_name AS full_name FROM Doctor WHERE dept_id = (SELECT dept_id FROM Department WHERE name = ?)")) {
                stmt.setString(1, (String) deptBox.getSelectedItem());
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    doctorBox.addItem(rs.getString("full_name"));
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        if (deptBox.getItemCount() > 0) {
            deptBox.setSelectedIndex(0);
        }

        assignBtn.addActionListener(e -> {
            String dept = (String) deptBox.getSelectedItem();
            String doctor = (String) doctorBox.getSelectedItem();

            if (dept == null || doctor == null) {
                JOptionPane.showMessageDialog(this, "Please select both department and doctor.");
                return;
            }

            try (Connection conn = DatabaseUtil.connect();
                 PreparedStatement updateStmt = conn.prepareStatement(
                         "UPDATE Appointment SET DeptID = (SELECT dept_id FROM Department WHERE name = ?), " +
                                 "DoctorID = (SELECT doctor_id FROM Doctor WHERE first_name || ' ' || last_name = ?), " +
                                 "Status = 'Confirmed' WHERE AppointmentID = ?")) {
                updateStmt.setString(1, dept);
                updateStmt.setString(2, doctor);
                updateStmt.setString(3, appointmentId);
                int updated = updateStmt.executeUpdate();
                if (updated > 0) {
                    JOptionPane.showMessageDialog(this, "Appointment assigned successfully.");
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Assignment failed.");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.add(new JLabel("Department:"));
        formPanel.add(deptBox);
        formPanel.add(new JLabel("Doctor:"));
        formPanel.add(doctorBox);

        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        container.add(formPanel, BorderLayout.NORTH);
        container.add(assignBtn, BorderLayout.SOUTH);

        add(container);
        setVisible(true);
    }
}
