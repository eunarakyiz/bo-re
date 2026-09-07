package com.mycompany.project;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Lets a Student reset their own password from the Login screen, before
 * they're logged in — needs their current password to prove identity, since
 * there's no email/SMS verification wired up. Students only; the one
 * Teacher/Admin account changes its password from the Admin Dashboard.
 */
public class ForgotPasswordPanel extends JPanel {

    private final JTextField usernameField;
    private final JPasswordField oldPasswordField;
    private final JPasswordField newPasswordField;
    private final JPasswordField confirmPasswordField;
    private final PillButton submitButton;

    public ForgotPasswordPanel(BoreApp app) {
        setOpaque(false);
        setLayout(new GridBagLayout());

        GlassPanel card = new GlassPanel(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(36, 48, 36, 48));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        JLabel title = new JLabel("Reset Password");
        title.setFont(UITheme.scriptFont(26));
        title.setForeground(Color.WHITE);
        card.add(title, c);
        c.gridwidth = 1;

        c.gridy = 1;
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        card.add(whiteLabel("USERNAME:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        usernameField = UITheme.styledTextField(16);
        card.add(usernameField, c);

        c.gridy = 2;
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        card.add(whiteLabel("CURRENT PASSWORD:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        oldPasswordField = UITheme.styledPasswordField(16);
        card.add(oldPasswordField, c);

        c.gridy = 3;
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        card.add(whiteLabel("NEW PASSWORD:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        newPasswordField = UITheme.styledPasswordField(16);
        card.add(newPasswordField, c);

        c.gridy = 4;
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        card.add(whiteLabel("CONFIRM NEW PASSWORD:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        confirmPasswordField = UITheme.styledPasswordField(16);
        card.add(confirmPasswordField, c);

        c.gridy = 5;
        c.gridx = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(22, 8, 6, 8);
        submitButton = new PillButton("UPDATE PASSWORD");
        submitButton.addActionListener(this::onSubmit);
        card.add(submitButton, c);

        c.gridy = 6;
        c.insets = new Insets(4, 8, 6, 8);
        JButton backLink = linkButton("Back to Log In");
        backLink.addActionListener(e -> app.showLogin());
        card.add(backLink, c);

        add(card);
    }

    /** Used by BoreApp to make this the window's default (Enter-triggers) button while this screen is shown. */
    public PillButton getSubmitButton() {
        return submitButton;
    }

    private JLabel whiteLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.uiBoldFont(13));
        l.setForeground(Color.WHITE);
        return l;
    }

    private JButton linkButton(String text) {
        JButton b = new JButton(text);
        b.setFont(UITheme.uiFont(12));
        b.setForeground(UITheme.ACCENT_SOFT);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void onSubmit(ActionEvent evt) {
        String username = usernameField.getText().trim();
        String oldPassword = new String(oldPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (username.isEmpty() || oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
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
                UserHandler.resetPasswordForStudent(username, oldPassword, newPassword);

        JOptionPane.showMessageDialog(this, result.message,
                result.success ? "Success" : "Failed",
                result.success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

        if (result.success) {
            usernameField.setText("");
            oldPasswordField.setText("");
            newPasswordField.setText("");
            confirmPasswordField.setText("");
        }
    }
}