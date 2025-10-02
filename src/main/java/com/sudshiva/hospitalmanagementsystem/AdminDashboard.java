package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AdminDashboard extends JFrame {

    private static final Color INDIGO = new Color(75, 0, 130);
    private final String adminName;
    private JPanel mainPanel;

    public AdminDashboard(String adminName) {
        this.adminName = adminName;

        setTitle("Admin Dashboard");
        setSize(850, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        mainPanel = new JPanel(null);
        mainPanel.setBounds(0, 0, 850, 650);
        mainPanel.setBackground(Color.WHITE);
        add(mainPanel);

        renderHeader();
        renderButtons();

        setVisible(true);
    }

    private void renderHeader() {
        JLabel greeting = new JLabel("Welcome, " + adminName + "!");
        greeting.setFont(new Font("Serif", Font.BOLD, 26));
        greeting.setForeground(INDIGO);
        greeting.setBounds(30, 30, 400, 30);
        mainPanel.add(greeting);
    }

    private void renderButtons() {
        int buttonWidth = 800;
        int buttonHeight = 50;
        int startY = 650 - (4 * (buttonHeight + 10)) - 30; // Adjust from bottom
        int x = (850 - buttonWidth) / 2; // Center align

        JButton doctorBtn = new JButton("Manage Doctors");
        ButtonStyler.style(doctorBtn);
        doctorBtn.setBounds(x, startY, buttonWidth, buttonHeight);
        mainPanel.add(doctorBtn);
        // doctorBtn.addActionListener(e -> new DoctorManagerForm());

        startY += buttonHeight + 10;
        JButton nurseBtn = new JButton("Manage Nurses");
        ButtonStyler.style(nurseBtn);
        nurseBtn.setBounds(x, startY, buttonWidth, buttonHeight);
        mainPanel.add(nurseBtn);
        // nurseBtn.addActionListener(e -> new NurseManagerForm());

        startY += buttonHeight + 10;
        JButton deptBtn = new JButton("Manage Departments");
        ButtonStyler.style(deptBtn);
        deptBtn.setBounds(x, startY, buttonWidth, buttonHeight);
        mainPanel.add(deptBtn);
        // deptBtn.addActionListener(e -> new DepartmentManagerForm());

        startY += buttonHeight + 10;
        JButton apptBtn = new JButton("Manage Appointments");
        ButtonStyler.style(apptBtn);
        apptBtn.setBounds(x, startY, buttonWidth, buttonHeight);
        mainPanel.add(apptBtn);
        apptBtn.addActionListener(e -> new ManageAppointments());
        
        startY = 325;
        JButton roomBtn = new JButton("Allocate Room");
        ButtonStyler.style(roomBtn);
        roomBtn.setBounds(x, startY, buttonWidth, buttonHeight);
        mainPanel.add(roomBtn);
        roomBtn.addActionListener(e -> new AllocateRoom());
        
        startY = 325 - (buttonHeight + 10);
        JButton billBtn = new JButton("Generate Bill");
        ButtonStyler.style(billBtn);
        billBtn.setBounds(x, startY, buttonWidth, buttonHeight);
        mainPanel.add(billBtn);
        billBtn.addActionListener(e -> new GenerateBill());
        startY += buttonHeight + 10;


    }
}
