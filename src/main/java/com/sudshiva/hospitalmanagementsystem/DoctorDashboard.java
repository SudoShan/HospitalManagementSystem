package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;

class EditMedicalRecord extends JFrame {

    public EditMedicalRecord(String doctorId) {
        setTitle("Edit Medical Record");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Appointment ID", "Patient ID", "Patient Name"}, 0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setBackground(new Color(250, 250, 255));
        table.setGridColor(Color.LIGHT_GRAY);

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(70, 130, 180));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 14));

        try (Connection conn = DatabaseUtil.connect()) {
            String query = "SELECT a.AppointmentID, a.PatientID, p.first_name || ' ' || p.last_name AS Name " +
                    "FROM Appointment a JOIN Patient p ON a.PatientID = p.PatientID " +
                    "WHERE a.DoctorID = ? AND a.Status = 'Admitted'";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, doctorId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getString("AppointmentID"), rs.getString("PatientID"), rs.getString("Name")});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    String apptId = table.getValueAt(row, 0).toString();
                    String patientId = table.getValueAt(row, 1).toString();
                    showOptions(patientId, doctorId, apptId);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
        setVisible(true);
    }

    private void showOptions(String patientId, String doctorId, String apptId) {
        String[] options = {"Add Diagnosis", "Add Treatment", "Discharge"};
        int choice = JOptionPane.showOptionDialog(this, "Choose an action:", "Medical Record Action",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        switch (choice) {
            case 0 -> addDiagnosis(patientId, doctorId);
            case 1 -> addTreatment(patientId, doctorId);
            case 2 -> dischargePatient(patientId, doctorId, apptId);
        }
    }

    private void addDiagnosis(String patientId, String doctorId) {
        String diagnosis = JOptionPane.showInputDialog(this, "Enter Diagnosis:");
        if (diagnosis != null && !diagnosis.isBlank()) {
            try (Connection conn = DatabaseUtil.connect()) {
                String query = "INSERT INTO diagnosis (PatientID, doctor_id, Diagnosis) VALUES (?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, patientId);
                stmt.setString(2, doctorId);
                stmt.setString(3, diagnosis);
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Diagnosis added successfully.");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void addTreatment(String patientId, String doctorId) {
        JPanel panel = new JPanel(new GridLayout(2, 2));
        JTextField diagField = new JTextField();
        JTextField treatField = new JTextField();
        panel.add(new JLabel("Diagnosis:"));
        panel.add(diagField);
        panel.add(new JLabel("Treatment:"));
        panel.add(treatField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Treatment", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try (Connection conn = DatabaseUtil.connect()) {
                String diag = diagField.getText().trim();
                String treat = treatField.getText().trim();

                if (!diag.isBlank()) {
                    PreparedStatement stmt1 = conn.prepareStatement("INSERT INTO diagnosis (PatientID, doctor_id, Diagnosis) VALUES (?, ?, ?)");
                    stmt1.setString(1, patientId);
                    stmt1.setString(2, doctorId);
                    stmt1.setString(3, diag);
                    stmt1.executeUpdate();
                }

                if (!treat.isBlank()) {
                    PreparedStatement stmt2 = conn.prepareStatement("INSERT INTO treatment (PatientID, doctor_id, Treatment) VALUES (?, ?, ?)");
                    stmt2.setString(1, patientId);
                    stmt2.setString(2, doctorId);
                    stmt2.setString(3, treat);
                    stmt2.executeUpdate();
                }

                JOptionPane.showMessageDialog(this, "Record updated successfully.");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void dischargePatient(String patientId, String doctorId, String apptId) {
        try (Connection conn = DatabaseUtil.connect()) {
            PreparedStatement stmt1 = conn.prepareStatement(
                    "UPDATE Appointment SET Status = 'Billing' WHERE AppointmentID = ?"
            );
            stmt1.setString(1, apptId);
            stmt1.executeUpdate();

            PreparedStatement stmt2 = conn.prepareStatement(
                    "UPDATE patient_history SET Discharge = ? WHERE PatientID = ? AND doctor_id = ?"
            );
            stmt2.setDate(1, new java.sql.Date(System.currentTimeMillis()));
            stmt2.setString(2, patientId);
            stmt2.setString(3, doctorId);
            stmt2.executeUpdate();

            JOptionPane.showMessageDialog(this, "Patient discharged successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}


public class DoctorDashboard extends JFrame {

    private static final Color INDIGO = new Color(75, 0, 130);
    private final String doctorId;
    private JPanel mainPanel;

    public DoctorDashboard(String doctorId) {
        this.doctorId = doctorId;
        setTitle("Doctor Dashboard");
        setSize(850, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);

        mainPanel = new JPanel(null);
        mainPanel.setBounds(0, 0, 850, 650);
        mainPanel.setBackground(Color.WHITE);
        add(mainPanel);

        renderDoctorDetails();
        renderActionButtons();

        setVisible(true);
    }

    private void renderDoctorDetails() {
        int y = 30;

        try (Connection conn = DatabaseUtil.connect()) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM doctor WHERE doctor_id = ?");
            stmt.setString(1, doctorId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                JLabel greeting = new JLabel("Hello, Dr. " + rs.getString("first_name"));
                greeting.setFont(new Font("Serif", Font.BOLD, 26));
                greeting.setForeground(INDIGO);
                greeting.setBounds(30, y, 400, 30);
                mainPanel.add(greeting);
                y += 50;

                y = addStyledInfo("Specialization:", rs.getString("specialisation"), y);
                y = addStyledInfo("Salary:", "₹" + rs.getInt("salary"), y);

                String supervisorId = rs.getString("supervisor_id");
                if (supervisorId != null && !supervisorId.trim().isEmpty()) {
                    y = addStyledInfo("Supervised By:", supervisorId, y);
                }

                y = addStyledInfo("Contact:", rs.getString("contact"), y);
                y = addStyledInfo("Email:", rs.getString("email_id"), y);
                y = addStyledInfo("Experience:", rs.getInt("experience") + " years", y);

                try {
                    PreparedStatement deptStmt = conn.prepareStatement("SELECT name FROM department WHERE lead_doctor_id = ?");
                    deptStmt.setString(1, doctorId);
                    ResultSet deptRS = deptStmt.executeQuery();
                    if (deptRS.next()) {
                        y = addStyledInfo("Leads Dept:", deptRS.getString("name"), y);
                    }
                } catch (SQLException ex) {
                    System.out.println("Could not fetch lead department: " + ex.getMessage());
                }

                try {
                    PreparedStatement worksDeptStmt = conn.prepareStatement(
                            "SELECT d.name FROM department d JOIN doctor_department dd ON d.deptid = dd.deptid WHERE dd.doctorid = ?");
                    worksDeptStmt.setString(1, doctorId);
                    ResultSet worksDeptRS = worksDeptStmt.executeQuery();
                    StringBuilder deptNames = new StringBuilder();
                    while (worksDeptRS.next()) {
                        if (deptNames.length() > 0) deptNames.append(", ");
                        deptNames.append(worksDeptRS.getString("name"));
                    }

                    if (deptNames.length() > 0) {
                        y = addStyledInfo("Works In:", deptNames.toString(), y);
                    }
                } catch (SQLException ex) {
                    System.out.println("Could not fetch working departments: " + ex.getMessage());
                }

            } else {
                JOptionPane.showMessageDialog(this, "Doctor not found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading doctor info.");
        }
    }

    private int addStyledInfo(String label, String value, int y) {
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        fieldLabel.setForeground(new Color(138, 43, 226)); // Violet
        fieldLabel.setBounds(30, y, 150, 25);
        mainPanel.add(fieldLabel);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        valueLabel.setBounds(180, y, 500, 25);
        mainPanel.add(valueLabel);

        return y + 35;
    }

    private void renderActionButtons() {
        int baseY = 400;
        int btnHeight = 40;
        int btnWidth = 770;
        int btnX = 40;
        int gap = 15;

        // "Appointments" Button - FIRST
        JButton appointmentsBtn = new JButton("Appointments");
        ButtonStyler.style(appointmentsBtn);
        appointmentsBtn.setBounds(btnX, baseY, btnWidth, btnHeight);
        mainPanel.add(appointmentsBtn);
        appointmentsBtn.addActionListener(e -> new FutureAppointments(doctorId));

        // "Show Patient History" Button
        JButton showHistoryBtn = new JButton("Edit Medical Record");
        ButtonStyler.style(showHistoryBtn);
        showHistoryBtn.setBounds(btnX, baseY + (btnHeight + gap), btnWidth, btnHeight);
        mainPanel.add(showHistoryBtn);
        showHistoryBtn.addActionListener(e -> new EditMedicalRecord(doctorId));

        // "View Nurses Managed" Button
        JButton viewNursesBtn = new JButton("View Nurses Managed");
        ButtonStyler.style(viewNursesBtn);
        viewNursesBtn.setBounds(btnX, baseY + 2 * (btnHeight + gap), btnWidth, btnHeight);
        mainPanel.add(viewNursesBtn);

        viewNursesBtn.addActionListener(e -> {
            try (Connection conn = DatabaseUtil.connect()) {
                String query = "SELECT n.nurse_id, n.first_name, n.last_name, n.shift, n.experience " +
                               "FROM nurse n " +
                               "JOIN doctor_nurse dn ON n.nurse_id = dn.nurse_id " +
                               "WHERE dn.doctor_id = ?";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, doctorId);
                ResultSet rs = stmt.executeQuery();

                String[] columnNames = {"ID", "Name", "Shift", "Experience"};
                DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

                while (rs.next()) {
                    String nurseId = rs.getString("nurse_id");
                    String fullName = rs.getString("first_name") + " " + rs.getString("last_name");
                    String shift = rs.getString("shift");
                    String experience = rs.getString("experience") + " years";
                    tableModel.addRow(new Object[]{nurseId, fullName, shift, experience});
                }

                if (tableModel.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(this, "No nurses assigned.");
                    return;
                }

                JTable nurseTable = new JTable(tableModel);
                nurseTable.setRowHeight(30);
                nurseTable.setBackground(new Color(230, 230, 250));
                nurseTable.setFont(new Font("Serif", Font.PLAIN, 14));
                nurseTable.setGridColor(new Color(211, 211, 211));

                JTableHeader header = nurseTable.getTableHeader();
                header.setBackground(new Color(138, 43, 226));
                header.setForeground(Color.WHITE);

                JScrollPane scrollPane = new JScrollPane(nurseTable);
                scrollPane.setPreferredSize(new Dimension(700, 400));

                JPanel panel = new JPanel(new BorderLayout());
                JLabel headingLabel = new JLabel("NURSES MANAGED", JLabel.CENTER);
                headingLabel.setFont(new Font("Serif", Font.BOLD, 24));
                headingLabel.setForeground(new Color(255, 0, 255));
                panel.add(headingLabel, BorderLayout.NORTH);
                panel.add(scrollPane, BorderLayout.CENTER);

                JOptionPane.showMessageDialog(this, panel, "Nurses Managed", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error fetching nurse list.");
            }
        });
    }

    private void openPatientHistoryPrompt() {
        JFrame inputFrame = new JFrame("Access Patient History");
        inputFrame.setSize(400, 200);
        inputFrame.setLayout(null);
        inputFrame.setLocationRelativeTo(null);

        JLabel label = new JLabel("Patient ID:");
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        label.setBounds(50, 30, 100, 25);
        inputFrame.add(label);

        JTextField patientIDField = new JTextField();
        TextFieldStyler.style(patientIDField, "Enter Patient ID");
        patientIDField.setBounds(50, 60, 300, 35);
        inputFrame.add(patientIDField);

        JButton continueBtn = new JButton("Continue");
        ButtonStyler.style(continueBtn);
        continueBtn.setBounds(120, 110, 150, 40);
        inputFrame.add(continueBtn);

        continueBtn.addActionListener(ev -> {
            String patientID = patientIDField.getText().trim();
            if (patientID.isEmpty() || patientID.equalsIgnoreCase("Enter Patient ID")) {
                JOptionPane.showMessageDialog(inputFrame, "Please enter a valid Patient ID.");
                return;
            }

            try (Connection conn = DatabaseUtil.connect()) {
                PreparedStatement checkPatient = conn.prepareStatement("SELECT * FROM patient WHERE PatientID = ?");
                checkPatient.setString(1, patientID);
                ResultSet rs = checkPatient.executeQuery();

                if (!rs.next()) {
                    JOptionPane.showMessageDialog(inputFrame, "Patient not found.");
                    return;
                }

                PreparedStatement checkHistory = conn.prepareStatement(
                        "SELECT * FROM patient_history WHERE PatientID = ? AND doctor_id = ?");
                checkHistory.setString(1, patientID);
                checkHistory.setString(2, doctorId);
                ResultSet histRS = checkHistory.executeQuery();

                if (!histRS.next()) {
                    PreparedStatement insertHistory = conn.prepareStatement(
                            "INSERT INTO patient_history (PatientID, doctor_id, Discharge) VALUES (?, ?, NULL)");
                    insertHistory.setString(1, patientID);
                    insertHistory.setString(2, doctorId);
                    insertHistory.executeUpdate();
                }

                // new PatientHistoryEditor(patientID, doctorId);
                inputFrame.dispose();

            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(inputFrame, "Database error: " + ex.getMessage());
            }
        });

        inputFrame.setVisible(true);
    }
}

class FutureAppointments extends JFrame {

    public FutureAppointments(String doctorId) {
        setTitle("Future Appointments");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Appointment ID", "Patient ID", "Date", "Time", "Department", "Description"}, 0
        );

        JTable table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setBackground(new Color(245, 245, 255));
        table.setGridColor(Color.LIGHT_GRAY);
        table.setDefaultEditor(Object.class, null); // Makes cells non-editable

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(100, 149, 237));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 14));

        // Double-click handler
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        String apptID = table.getValueAt(row, 0).toString();
                        String patientID = table.getValueAt(row, 1).toString();
                        String dateStr = table.getValueAt(row, 2).toString();
                        String timeStr = table.getValueAt(row, 3).toString();

                        try {
                            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy hh:mm a");
                            Date apptDateTime = sdf.parse(dateStr + " " + timeStr);
                            if (new Date().after(apptDateTime)) {
                                new AddRecord(doctorId, patientID, apptID);
                            } else {
                                JOptionPane.showMessageDialog(null, "Appointment hasn't occurred yet.");
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                }
            }
        });

        // Fetching data
        try (Connection conn = DatabaseUtil.connect()) {
            String query = "SELECT a.AppointmentID, a.PatientID, a.ApptDateTime, d.name, a.Description " +
                           "FROM Appointment a " +
                           "JOIN Department d ON a.DeptID = d.dept_id " +
                           "WHERE a.DoctorID = ? AND a.Status = 'Confirmed'" +
                           "ORDER BY a.ApptDateTime ASC";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, doctorId);
            ResultSet rs = stmt.executeQuery();

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy");
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");

            while (rs.next()) {
                String apptID = rs.getString("AppointmentID");
                String patientID = rs.getString("PatientID");
                Timestamp apptDateTime = rs.getTimestamp("ApptDateTime");
                String date = dateFormat.format(apptDateTime);
                String time = timeFormat.format(apptDateTime);
                String deptName = rs.getString("name");
                String desc = rs.getString("Description");

                tableModel.addRow(new Object[]{apptID, patientID, date, time, deptName, desc});
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching appointments.");
        }

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }
}

class AddRecord extends JFrame {
    public AddRecord(String doctorId, String patientId, String apptId) {
        setTitle("Add Patient Record");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JTextArea diagnosisArea = new JTextArea(3, 30);
        diagnosisArea.setBorder(BorderFactory.createTitledBorder("Diagnosis"));
        diagnosisArea.setLineWrap(true);

        JTextArea treatmentArea = new JTextArea(3, 30);
        treatmentArea.setBorder(BorderFactory.createTitledBorder("Treatment"));
        treatmentArea.setLineWrap(true);

        JButton admitButton = new JButton("Admit");
        JButton dischargeButton = new JButton("Discharge");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(admitButton);
        buttonPanel.add(dischargeButton);

        inputPanel.add(diagnosisArea);
        inputPanel.add(treatmentArea);
        inputPanel.add(buttonPanel);

        add(inputPanel, BorderLayout.CENTER);

        admitButton.addActionListener(e -> handleRecord(doctorId, patientId, apptId, diagnosisArea.getText(), treatmentArea.getText(), false));
        dischargeButton.addActionListener(e -> handleRecord(doctorId, patientId, apptId, diagnosisArea.getText(), treatmentArea.getText(), true));

        setVisible(true);
    }

    private void handleRecord(String doctorId, String patientId, String apptId, String diagnosis, String treatment, boolean isDischarge) {
        if (diagnosis.isEmpty() || treatment.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both diagnosis and treatment.");
            return;
        }

        try (Connection conn = DatabaseUtil.connect()) {
            conn.setAutoCommit(false);

            PreparedStatement historyStmt = conn.prepareStatement(
                "MERGE INTO patient_history ph USING dual ON (ph.PatientID=? AND ph.doctor_id=?) " +
                "WHEN MATCHED THEN UPDATE SET Discharge=? " +
                "WHEN NOT MATCHED THEN INSERT (PatientID, doctor_id, Discharge) VALUES (?, ?, ?)"
            );
            java.sql.Date sqlDate = isDischarge ? new java.sql.Date(System.currentTimeMillis()) : null;

            historyStmt.setString(1, patientId);
            historyStmt.setString(2, doctorId);

            if (sqlDate != null) {
                historyStmt.setDate(3, sqlDate);
            } else {
                historyStmt.setNull(3, java.sql.Types.DATE);
            }

            historyStmt.setString(4, patientId);
            historyStmt.setString(5, doctorId);

            if (sqlDate != null) {
                historyStmt.setDate(6, sqlDate);
            } else {
                historyStmt.setNull(6, java.sql.Types.DATE);
            }

            historyStmt.executeUpdate();


            PreparedStatement diagStmt = conn.prepareStatement(
                "INSERT INTO diagnosis (PatientID, doctor_id, Diagnosis) VALUES (?, ?, ?)"
            );
            diagStmt.setString(1, patientId);
            diagStmt.setString(2, doctorId);
            diagStmt.setString(3, diagnosis);
            diagStmt.executeUpdate();

            PreparedStatement treatStmt = conn.prepareStatement(
                "INSERT INTO treatment (PatientID, doctor_id, Treatment) VALUES (?, ?, ?)"
            );
            treatStmt.setString(1, patientId);
            treatStmt.setString(2, doctorId);
            treatStmt.setString(3, treatment);
            treatStmt.executeUpdate();

            PreparedStatement statusUpdate = conn.prepareStatement(
                "UPDATE Appointment SET Status = ? WHERE AppointmentID = ?"
            );
            statusUpdate.setString(1, isDischarge ? "Discharged" : "Admitted");
            statusUpdate.setString(2, apptId);
            statusUpdate.executeUpdate();

            conn.commit();
            JOptionPane.showMessageDialog(this, "Record updated successfully!");
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating patient record.");
        }
    }
}


