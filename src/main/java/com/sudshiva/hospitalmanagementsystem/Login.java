package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Login extends JFrame {

    public Login() {
        setTitle("Hospital Management System - Role Selection");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 400);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel titleLabel = new JLabel("Welcome to GET WELL Hospital", SwingConstants.CENTER);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setForeground(new Color(75, 0, 130)); // Indigo
        titleLabel.setFont(new Font("Serif", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0)); // Top padding

        JLabel label = new JLabel("Who are you?");
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setFont(new Font("Arial", Font.BOLD, 20));
        label.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));

        panel.add(titleLabel);
        panel.add(label);
        String[] roles = {"Patient", "Visitor", "Doctor", "Nurse", "Admin"};
        for (String role : roles) {
            JButton button = new JButton(role);
            ButtonStyler.style(button);
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setMaximumSize(new Dimension(200, 40));
            button.setFont(new Font("Arial", Font.PLAIN, 16));
            button.addActionListener(e -> openRoleFrame(role));
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            panel.add(button);
        }

        getContentPane().add(panel);
    }

    private void openRoleFrame(String role) {
        if(role.equals("Patient")){
            new PatientLogin();
        }
        else if(role.equals("Visitor")){
            new VisitorLogin();
        }
        else if(role.equals("Admin")){
            new AdminLogin();
        }
        else if(role.equals("Doctor")){
            new DoctorLogin();
        }
    }
}
