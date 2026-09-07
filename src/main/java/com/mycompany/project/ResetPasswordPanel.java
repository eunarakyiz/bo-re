package com.mycompany.project;

import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

/** Change-password form, shared by the student and admin dashboards. */
public class ResetPasswordPanel extends JPanel {

    private final JPasswordField oldPasswordField;
    private final JPasswordField newPasswordField;
    private final JPasswordField confirmPasswordField;
    private final PillButton submitButton;

    public ResetPasswordPanel() {
        setOpaque(false);
        setLayout(new GridBagLayout());

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        add(DashboardUI.sectionTitle("Reset Password"), c);
        c.gridwidth = 1;

        c.gridy = 1;
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        add(whiteLabel("CURRENT PASSWORD:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        oldPasswordField = UITheme.styledPasswordField(16);
        add(oldPasswordField, c);

        c.gridy = 2;
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        add(whiteLabel("NEW PASSWORD:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        newPasswordField = UITheme.styledPasswordField(16);
        add(newPasswordField, c);

        c.gridy = 3;
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        add(whiteLabel("CONFIRM NEW PASSWORD:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        confirmPasswordField = UITheme.styledPasswordField(16);
        add(confirmPasswordField, c);

        c.gridy = 4;
        c.gridx = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(22, 8, 6, 8);
        submitButton = new PillButton("UPDATE PASSWORD");
        submitButton.addActionListener(e -> onSubmit());
        add(submitButton, c);
    }

    /** Used by the dashboards to make this the window's default (Enter-triggers) button while this tab is active. */
    public PillButton getSubmitButton() {
        return submitButton;
    }

    private JLabel whiteLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.uiBoldFont(13));
        l.setForeground(Color.WHITE);
        return l;
    }

    private void onSubmit() {
        String oldPassword = new String(oldPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (newPassword.length() < 6) {
            JOptionPane.showMessageDialog(this, "New password must be at least 6 characters.",
                    "Weak password", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "New password and confirmation don't match.",
                    "Passwords don't match", JOptionPane.WARNING_MESSAGE);
            return;
        }

        UserHandler.RegisterResult result =
                UserHandler.resetPassword(Session.getUserId(), oldPassword, newPassword);

        JOptionPane.showMessageDialog(this, result.message,
                result.success ? "Success" : "Failed",
                result.success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

        if (result.success) {
            oldPasswordField.setText("");
            newPasswordField.setText("");
            confirmPasswordField.setText("");
        }
    }
}