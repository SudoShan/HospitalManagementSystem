package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ButtonStyler {

    // Indigo color
    private static final Color INDIGO = new Color(75, 0, 130);

    public static void style(JButton button) {
        button.setFocusPainted(false);
        button.setBackground(INDIGO);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.PLAIN, 16));
        button.setBorder(BorderFactory.createLineBorder(INDIGO, 1));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add hover effects
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(Color.WHITE);
                button.setForeground(INDIGO);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(INDIGO);
                button.setForeground(Color.WHITE);
            }
        });
    }
}
