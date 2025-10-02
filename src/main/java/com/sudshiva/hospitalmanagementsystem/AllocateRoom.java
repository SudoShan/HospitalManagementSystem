package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class AllocateRoom extends JFrame {

    private JTable patientTable;
    private JComboBox<String> roomTypeDropdown;
    private JButton allocateButton;
    private DefaultTableModel model;

    public AllocateRoom() {
        setTitle("Allocate Room");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        model = new DefaultTableModel(new String[]{"PatientID", "Patient Name", "Doctor Name"}, 0);
        patientTable = new JTable(model);
        fetchAdmittedPatients();
        add(new JScrollPane(patientTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout());
        roomTypeDropdown = new JComboBox<>();
        populateRoomTypes();
        allocateButton = new JButton("Allocate Room");
        ButtonStyler.style(allocateButton);

        bottomPanel.add(new JLabel("Select Room Type:"));
        bottomPanel.add(roomTypeDropdown);
        bottomPanel.add(allocateButton);
        add(bottomPanel, BorderLayout.SOUTH);

        allocateButton.addActionListener(e -> allocateRoom());

        setVisible(true);
    }

    private void populateRoomTypes() {
        try (Connection con = DatabaseUtil.connect()) {
            String query = "SELECT DISTINCT Type FROM Room ORDER BY Type";
            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            roomTypeDropdown.removeAllItems();
            while (rs.next()) {
                roomTypeDropdown.addItem(rs.getString("Type"));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading room types: " + e.getMessage());
        }
    }

    private void fetchAdmittedPatients() {
        try (Connection con = DatabaseUtil.connect()) {
            String query = """
                SELECT a.PatientID, p.first_name || ' ' || p.last_name AS PatientName,
                       d.first_name || ' ' || d.last_name AS DoctorName
                FROM Appointment a
                JOIN Patient p ON a.PatientID = p.PatientID
                JOIN Doctor d ON a.DoctorID = d.Doctor_ID
                WHERE a.Status = 'Admitted'
                  AND a.PatientID NOT IN (SELECT PatientID FROM InPatient)
            """;
            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("PatientID"));
                row.add(rs.getString("PatientName"));
                row.add(rs.getString("DoctorName"));
                model.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error fetching patients: " + e.getMessage());
        }
    }

    private void allocateRoom() {
        int selectedRow = patientTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a patient.");
            return;
        }

        String patientID = model.getValueAt(selectedRow, 0).toString();
        String roomType = (String) roomTypeDropdown.getSelectedItem();

        try (Connection con = DatabaseUtil.connect()) {
            // Find an available room with the selected type
            String roomQuery = """
                SELECT r.RoomID 
                FROM Room r 
                JOIN RoomStatus rs ON r.RoomID = rs.RoomID 
                WHERE r.Type = ? AND rs.Status = 'Available'
                FETCH FIRST 1 ROWS ONLY
            """;
            PreparedStatement psRoom = con.prepareStatement(roomQuery);
            psRoom.setString(1, roomType);
            ResultSet rsRoom = psRoom.executeQuery();

            if (rsRoom.next()) {
                String roomID = rsRoom.getString("RoomID");

                // Insert into InPatient
                String insert = "INSERT INTO InPatient (InDate, RoomID, PatientID) VALUES (SYSDATE, ?, ?)";
                PreparedStatement psInsert = con.prepareStatement(insert);
                psInsert.setString(1, roomID);
                psInsert.setString(2, patientID);
                psInsert.executeUpdate();

                // Update RoomStatus to Occupied
                String updateStatus = "UPDATE RoomStatus SET Status = 'Occupied' WHERE RoomID = ?";
                PreparedStatement psUpdate = con.prepareStatement(updateStatus);
                psUpdate.setString(1, roomID);
                psUpdate.executeUpdate();

                JOptionPane.showMessageDialog(this, "Room " + roomID + " allocated to patient " + patientID);
                model.removeRow(selectedRow);

            } else {
                JOptionPane.showMessageDialog(this, "No available rooms of type: " + roomType);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error allocating room: " + e.getMessage());
        }
    }
}
