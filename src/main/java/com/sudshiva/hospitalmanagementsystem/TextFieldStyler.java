package com.sudshiva.hospitalmanagementsystem;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class TextFieldStyler {

    private static final Color INDIGO = new Color(75, 0, 130);
    private static final Color GRAY = new Color(200, 200, 200);

    public static void style(JTextField textField, String placeholder) {
        textField.setText(placeholder);
        textField.setForeground(Color.GRAY);
        textField.setFont(new Font("Arial", Font.PLAIN, 14));
        textField.setBorder(BorderFactory.createLineBorder(GRAY, 1));
        textField.setMargin(new Insets(8, 10, 8, 10));

        Border focusedBorder = BorderFactory.createLineBorder(INDIGO, 2);
        Border unfocusedBorder = BorderFactory.createLineBorder(GRAY, 1);

        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                textField.setBorder(focusedBorder);
                if (textField.getText().equals(placeholder)) {
                    textField.setText("");
                    textField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                textField.setBorder(unfocusedBorder);
                if (textField.getText().isEmpty()) {
                    textField.setText(placeholder);
                    textField.setForeground(Color.GRAY);
                }
            }
        });
    }
}
