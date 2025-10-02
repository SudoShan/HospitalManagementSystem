package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class GenerateBill extends JFrame {
    JTable table;
    DefaultTableModel model;

    public GenerateBill() {
        setTitle("Generate Bill");
        setSize(1000, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        model = new DefaultTableModel(new Object[]{"AppointmentID", "PatientID", "RoomID", "InDate", "Generate Bill"}, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        table.getColumn("Generate Bill").setCellRenderer(new ButtonRenderer());
        table.getColumn("Generate Bill").setCellEditor(new ButtonEditor(new JCheckBox()));

        loadData();

        setVisible(true);
    }

    private void loadData() {
        try (Connection conn = DatabaseUtil.connect()) {
            String sql = "SELECT a.AppointmentID, a.PatientID, i.RoomID, i.InDate " +
                         "FROM Appointment a JOIN InPatient i ON a.PatientID = i.PatientID " +
                         "WHERE a.Status = 'Billing'";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("AppointmentID"),
                        rs.getString("PatientID"),
                        rs.getString("RoomID"),
                        rs.getDate("InDate"),
                        "Generate"
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load data");
        }
    }

        private void generateBill(String appointmentID, String roomID, Date inDate) {
        try (Connection conn = DatabaseUtil.connect()) {
            long daysStayed = ChronoUnit.DAYS.between(inDate.toLocalDate(), LocalDate.now());
            if (daysStayed == 0) daysStayed = 1;

            String roomTypeSql = "SELECT Type FROM Room WHERE RoomID = ?";
            PreparedStatement stmt = conn.prepareStatement(roomTypeSql);
            stmt.setString(1, roomID);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String type = rs.getString("Type");
                int rate = switch (type) {
                    case "Single" -> 2000;
                    case "Double" -> 2500;
                    case "Deluxe" -> 3500;
                    case "Suite" -> 5000;
                    case "General Ward" -> 1000;
                    default -> 0;
                };

                double amount = rate * daysStayed;

                // Insert into Billing
                String insertBill = "INSERT INTO Billing (AppointmentID, Amount) VALUES (?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertBill);
                insertStmt.setString(1, appointmentID);
                insertStmt.setDouble(2, amount);
                insertStmt.executeUpdate();

                // Make Room Available
                String updateRoom = "UPDATE RoomStatus SET Status = 'Available' WHERE RoomID = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateRoom);
                updateStmt.setString(1, roomID);
                updateStmt.executeUpdate();

                // Update Appointment Status
                String updateAppointment = "UPDATE Appointment SET Status = 'PaymentPending' WHERE AppointmentID = ?";
                PreparedStatement updateAppt = conn.prepareStatement(updateAppointment);
                updateAppt.setString(1, appointmentID);
                updateAppt.executeUpdate();

                JOptionPane.showMessageDialog(this, "Bill Generated: ₹" + amount);

                // Reload frame
                dispose();
                new GenerateBill();
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Billing failed.");
        }
    }


    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setText("Generate");
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private final JButton button;
        private String appointmentID, roomID;
        private Date inDate;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton("Generate");
            button.addActionListener(e -> {
                generateBill(appointmentID, roomID, inDate);
                fireEditingStopped();
            });
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            appointmentID = table.getValueAt(row, 0).toString();
            roomID = table.getValueAt(row, 2).toString();
            inDate = Date.valueOf(table.getValueAt(row, 3).toString());
            return button;
        }

        public Object getCellEditorValue() {
            return "Generate";
        }
    }
}
