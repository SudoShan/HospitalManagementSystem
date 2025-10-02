package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class PatientDashboard extends JFrame {
    private static final Color INDIGO = new Color(75, 0, 130);

    public PatientDashboard(String patientID) {
        setTitle("Patient Dashboard");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));

        JLabel greetingLabel = new JLabel("Hello");
        greetingLabel.setFont(new Font("Serif", Font.BOLD, 22));
        greetingLabel.setForeground(INDIGO);

        JLabel idLabel = new JLabel("Patient ID: " + patientID);
        idLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        JLabel visitorsLabel = new JLabel();
        JLabel consultationLabel = new JLabel();

        headerPanel.add(greetingLabel);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(idLabel);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(visitorsLabel);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(consultationLabel);

        JButton myVisitorsBtn = new JButton("My Visitors");
        ButtonStyler.style(myVisitorsBtn);
        JButton myMedicalBtn = new JButton("My Medical Record");
        ButtonStyler.style(myMedicalBtn);
        JButton insuranceBtn = new JButton("Insurance Details");
        ButtonStyler.style(insuranceBtn);
        JButton makeAppointmentBtn = new JButton("Make an Appointment");
        ButtonStyler.style(makeAppointmentBtn);
        JButton appointmentStatusBtn = new JButton("Appointment Status");
        ButtonStyler.style(appointmentStatusBtn);

        myVisitorsBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        myMedicalBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        insuranceBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        makeAppointmentBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        appointmentStatusBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        JButton pendingBillBtn = new JButton("Pending Bill");
        ButtonStyler.style(pendingBillBtn);
        pendingBillBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        buttonPanel.add(myVisitorsBtn);
        buttonPanel.add(Box.createVerticalStrut(10));
        buttonPanel.add(myMedicalBtn);
        buttonPanel.add(Box.createVerticalStrut(10));
        buttonPanel.add(insuranceBtn);
        buttonPanel.add(Box.createVerticalStrut(10));
        buttonPanel.add(makeAppointmentBtn);
        buttonPanel.add(Box.createVerticalStrut(10));
        buttonPanel.add(appointmentStatusBtn);
        buttonPanel.add(Box.createVerticalStrut(10));
        buttonPanel.add(pendingBillBtn);
        

        add(headerPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);

        try (Connection conn = DatabaseUtil.connect()) {
            String query = "SELECT First_Name, Last_Name FROM Patient WHERE PatientID = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, patientID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                greetingLabel.setText("Hello, " + rs.getString("First_Name") + " " + rs.getString("Last_Name"));
            }

            PreparedStatement countStmt = conn.prepareStatement("SELECT COUNT(*) FROM Visited_By WHERE PatientID = ?");
            countStmt.setString(1, patientID);
            ResultSet countRs = countStmt.executeQuery();
            if (countRs.next()) visitorsLabel.setText("Visitors: " + countRs.getInt(1));

            PreparedStatement consultStmt = conn.prepareStatement("SELECT COUNT(DISTINCT doctor_id) FROM patient_history WHERE PatientID = ?");
            consultStmt.setString(1, patientID);
            ResultSet consultRs = consultStmt.executeQuery();
            if (consultRs.next()) consultationLabel.setText("Consultations: " + consultRs.getInt(1));

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading dashboard: " + ex.getMessage());
        }

        myVisitorsBtn.addActionListener(e -> new VisitorList(patientID));
        myMedicalBtn.addActionListener(e -> new MedicalRecord(patientID));
        insuranceBtn.addActionListener(e -> new InsuranceFrame(patientID));
        makeAppointmentBtn.addActionListener(e -> new AppointmentForm(patientID));
        appointmentStatusBtn.addActionListener(e -> new PatientAppointments(patientID));
        pendingBillBtn.addActionListener(e -> new PayBill(patientID));
        setVisible(true);
    }
}


// InsuranceFrame.java
class InsuranceFrame extends JFrame {
    public InsuranceFrame(String patientID) {
        setTitle("Insurance Details");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        DefaultTableModel model = new DefaultTableModel(new String[]{"InsuranceID", "Amount", "Validity", "Expiration Date", "Claim Status"}, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton addBtn = new JButton("Add Insurance");
        ButtonStyler.style(addBtn);
        JButton editBtn = new JButton("Edit Selected");
        ButtonStyler.style(editBtn);

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(addBtn);
        bottomPanel.add(editBtn);

        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        try (Connection conn = DatabaseUtil.connect()) {
            String sql = "SELECT i.InsuranceID, d.Amount, d.Validity, TO_CHAR(i.Expiration_Date, 'YYYY-MM-DD'), i.Claim_Status " +
                         "FROM Insurance i JOIN Insurance_Detail d ON i.InsuranceID = d.InsuranceID WHERE i.PatientID = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, patientID);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1), rs.getDouble(2), rs.getString(3), rs.getString(4), rs.getString(5)
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading insurance details: " + e.getMessage());
        }

        addBtn.addActionListener(e -> new AddEditInsuranceDialog(this, patientID, null));
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a row to edit.");
                return;
            }
            int insuranceId = (int) model.getValueAt(row, 0);
            new AddEditInsuranceDialog(this, patientID, insuranceId);
        });

        setVisible(true);
    }
}

// AddEditInsuranceDialog.java
class AddEditInsuranceDialog extends JDialog {
    public AddEditInsuranceDialog(JFrame parent, String patientID, Integer insuranceID) {
        super(parent, insuranceID == null ? "Add Insurance" : "Edit Insurance", true);
        setSize(450, 300);
        setLocationRelativeTo(parent);

        JPanel contentPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20)); // Padding around content

        JTextField amountField = new JTextField();
        JTextField validityField = new JTextField();
        JTextField expiryField = new JTextField();
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Pending", "Approved", "Rejected"});

        contentPanel.add(new JLabel("Amount:"));
        contentPanel.add(amountField);
        contentPanel.add(new JLabel("Validity:"));
        contentPanel.add(validityField);
        contentPanel.add(new JLabel("Expiration Date (YYYY-MM-DD):"));
        contentPanel.add(expiryField);
        contentPanel.add(new JLabel("Claim Status:"));
        contentPanel.add(statusBox);

        JButton saveBtn = new JButton("Save");
        ButtonStyler.style(saveBtn);

        contentPanel.add(new JLabel());  // empty cell
        contentPanel.add(saveBtn);

        add(contentPanel); // Add to dialog

        // Load data if editing
        if (insuranceID != null) {
            try (Connection conn = DatabaseUtil.connect()) {
                String sql = "SELECT d.Amount, d.Validity, i.Expiration_Date, i.Claim_Status " +
                             "FROM Insurance i JOIN Insurance_Detail d ON i.InsuranceID = d.InsuranceID " +
                             "WHERE i.InsuranceID = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, insuranceID);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    amountField.setText(String.valueOf(rs.getDouble(1)));
                    validityField.setText(rs.getString(2));
                    expiryField.setText(rs.getString(3));
                    statusBox.setSelectedItem(rs.getString(4));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        // Save or Update logic
        saveBtn.addActionListener(e -> {
            try (Connection conn = DatabaseUtil.connect()) {
                if (insuranceID == null) {
                    PreparedStatement getMax = conn.prepareStatement("SELECT COALESCE(MAX(InsuranceID), 0) + 1 FROM Insurance");
                    ResultSet rs = getMax.executeQuery();
                    rs.next();
                    int newId = rs.getInt(1);

                    PreparedStatement insertDetail = conn.prepareStatement("INSERT INTO Insurance_Detail VALUES (?, ?, ?)");
                    insertDetail.setInt(1, newId);
                    insertDetail.setDouble(2, Double.parseDouble(amountField.getText()));
                    insertDetail.setString(3, validityField.getText());
                    insertDetail.executeUpdate();

                    PreparedStatement insertInsurance = conn.prepareStatement("INSERT INTO Insurance VALUES (?, ?, TO_DATE(?, 'YYYY-MM-DD'), ?)");
                    insertInsurance.setInt(1, newId);
                    insertInsurance.setString(2, patientID);
                    insertInsurance.setString(3, expiryField.getText());
                    insertInsurance.setString(4, statusBox.getSelectedItem().toString());
                    insertInsurance.executeUpdate();
                } else {
                    PreparedStatement updateDetail = conn.prepareStatement("UPDATE Insurance_Detail SET Amount = ?, Validity = ? WHERE InsuranceID = ?");
                    updateDetail.setDouble(1, Double.parseDouble(amountField.getText()));
                    updateDetail.setString(2, validityField.getText());
                    updateDetail.setInt(3, insuranceID);
                    updateDetail.executeUpdate();

                    PreparedStatement updateInsurance = conn.prepareStatement("UPDATE Insurance SET Expiration_Date = TO_DATE(?, 'YYYY-MM-DD'), Claim_Status = ? WHERE InsuranceID = ?");
                    updateInsurance.setString(1, expiryField.getText());
                    updateInsurance.setString(2, statusBox.getSelectedItem().toString());
                    updateInsurance.setInt(3, insuranceID);
                    updateInsurance.executeUpdate();
                }
                JOptionPane.showMessageDialog(this, "Insurance saved successfully.");
                dispose();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error saving insurance: " + ex.getMessage());
            }
        });

        setVisible(true);
    }
}




class VisitorList extends JFrame {
    public VisitorList(String patientID) {
        setTitle("My Visitors");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] columnNames = {"First Name", "Last Name", "Contact", "Relationship", "Visit Date", "Visit Time"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        try (Connection conn = DatabaseUtil.connect()) {
            String sql = "SELECT v.First_Name, v.Last_Name, v.Contact, pvr.Relationship, vb.Visit_Date, TO_CHAR(vb.Visit_Time, 'HH24:MI:SS') AS Visit_Time " +
                         "FROM Visited_By vb " +
                         "JOIN Visitor v ON vb.VisitorID = v.VisitorID " +
                         "JOIN Patient_Visitor_Relationship pvr ON vb.PatientID = pvr.PatientID AND vb.VisitorID = pvr.VisitorID " +
                         "WHERE vb.PatientID = ? " +
                         "ORDER BY vb.Visit_Date DESC, vb.Visit_Time DESC";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, patientID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String first = rs.getString("First_Name");
                String last = rs.getString("Last_Name");
                String contact = rs.getString("Contact");
                String relation = rs.getString("Relationship");
                String date = rs.getDate("Visit_Date").toString();
                String time = rs.getString("Visit_Time");
                model.addRow(new Object[]{first, last, contact, relation, date, time});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching visitors: " + ex.getMessage());
        }

        add(scrollPane);
        setVisible(true);
    }
}

class MedicalRecord extends JFrame {
    public MedicalRecord(String patientID) {
        setTitle("My Medical Record");
        setSize(900, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] columnNames = {"Doctor ID", "Discharge Date", "Diagnosis", "Treatment"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        try (Connection conn = DatabaseUtil.connect()) {
            String sql = "SELECT ph.doctor_id, ph.Discharge, d.Diagnosis, t.Treatment " +
                         "FROM patient_history ph " +
                         "LEFT JOIN diagnosis d ON ph.PatientID = d.PatientID AND ph.doctor_id = d.doctor_id " +
                         "LEFT JOIN treatment t ON ph.PatientID = t.PatientID AND ph.doctor_id = t.doctor_id " +
                         "WHERE ph.PatientID = ? " +
                         "ORDER BY ph.Discharge DESC";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, patientID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String docId = rs.getString("doctor_id");
                String discharge = rs.getDate("Discharge") != null ? rs.getDate("Discharge").toString() : "N/A";
                String diagnosis = rs.getString("Diagnosis") != null ? rs.getString("Diagnosis") : "-";
                String treatment = rs.getString("Treatment") != null ? rs.getString("Treatment") : "-";
                model.addRow(new Object[]{docId, discharge, diagnosis, treatment});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching medical records: " + ex.getMessage());
        }

        add(scrollPane);
        setVisible(true);
    }
}

class PayBill extends JFrame {
    JTable table;
    DefaultTableModel model;
    String patientID;

    public PayBill(String patientID) {
        this.patientID = patientID;
        setTitle("Pending Bills");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        model = new DefaultTableModel(new Object[]{"AppointmentID", "Amount", "Pay"}, 0);
        table = new JTable(model);
        table.getColumn("Pay").setCellRenderer(new ButtonRenderer());
        table.getColumn("Pay").setCellEditor(new ButtonEditor(new JCheckBox()));

        add(new JScrollPane(table), BorderLayout.CENTER);

        loadData();
        setVisible(true);
    }

    private void loadData() {
        try (Connection conn = DatabaseUtil.connect()) {
            String sql = "SELECT b.AppointmentID, b.Amount " +
                         "FROM Billing b JOIN Appointment a ON b.AppointmentID = a.AppointmentID " +
                         "WHERE a.PatientID = ? AND a.Status = 'PaymentPending'";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, patientID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("AppointmentID"),
                        rs.getDouble("Amount"),
                        "Pay"
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load bills.");
        }
    }

    private void payBill(String appointmentID) {
        try (Connection conn = DatabaseUtil.connect()) {
            String updateSql = "UPDATE Appointment SET Status = 'Discharged' WHERE AppointmentID = ?";
            PreparedStatement stmt = conn.prepareStatement(updateSql);
            stmt.setString(1, appointmentID);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Payment successful. Appointment marked as Discharged.");
            dispose();
            new PayBill(patientID);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Payment failed.");
        }
    }

    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setText("Pay");
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private final JButton button;
        private String appointmentID;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton("Pay");
            button.addActionListener(e -> {
                payBill(appointmentID);
                fireEditingStopped();
            });
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            appointmentID = table.getValueAt(row, 0).toString();
            return button;
        }

        public Object getCellEditorValue() {
            return "Pay";
        }
    }
}
