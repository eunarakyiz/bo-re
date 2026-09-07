package com.mycompany.project;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Login card. Same authentication logic as the original Login.java, just
 * living inside the shared single window instead of its own JFrame.
 */
public class LoginPanel extends JPanel {

    private final BoreApp app;
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JComboBox<String> roleBox;
    private final JButton forgotPasswordLink;
    private final PillButton loginBtn;

    public LoginPanel(BoreApp app) {
        this.app = app;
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
        JLabel title = new JLabel("Welcome Back!");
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
        card.add(whiteLabel("PASSWORD:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        passwordField = UITheme.styledPasswordField(16);
        card.add(passwordField, c);

        c.gridy = 3;
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        card.add(whiteLabel("ROLE:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        roleBox = UITheme.styledComboBox(new String[]{"Student", "Teacher / Admin"});
        card.add(roleBox, c);

        // Self-service reset is only for Students — the one Teacher/Admin
        // account changes its password from inside the Admin Dashboard.
        c.gridy = 4;
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 8, 6, 8);
        forgotPasswordLink = linkButton("Forgot / reset password?");
        forgotPasswordLink.addActionListener(e -> app.showForgotPassword());
        card.add(forgotPasswordLink, c);
        c.insets = new Insets(8, 8, 8, 8);

        roleBox.addActionListener(e -> updateForgotPasswordVisibility());
        updateForgotPasswordVisibility();

        c.gridy = 5;
        c.gridx = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(20, 8, 6, 8);
        loginBtn = new PillButton("LOG IN");
        loginBtn.addActionListener(this::onLogin);
        card.add(loginBtn, c);

        c.gridy = 6;
        c.insets = new Insets(4, 8, 6, 8);
        JButton signupLink = linkButton("Don't have an account? Sign up");
        signupLink.addActionListener(e -> app.showSignup());
        card.add(signupLink, c);

        add(card);
    }

    /** Used by BoreApp to make this the window's default (Enter-triggers) button while this screen is shown. */
    public PillButton getLoginButton() {
        return loginBtn;
    }

    private void updateForgotPasswordVisibility() {
        forgotPasswordLink.setVisible("Student".equals(roleBox.getSelectedItem()));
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

    private void onLogin(ActionEvent evt) {
        String username = usernameField.getText().trim();
        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);
        String role = (String) roleBox.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both a username and password.",
                    "Missing information",
                    JOptionPane.WARNING_MESSAGE);
            passwordField.setText("");
            return;
        }

        if ("Student".equals(role)) {
            handleStudentLogin(username, password);
        } else if ("Teacher / Admin".equals(role)) {
            handleTeacherLogin(username, password);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Please select a role (Student or Teacher / Admin).",
                    "Role required",
                    JOptionPane.WARNING_MESSAGE);
        }

        Arrays.fill(passwordChars, '0');
        passwordField.setText("");
    }

    private void handleStudentLogin(String username, String password) {
        UserHandler.AuthResult result = UserHandler.authenticateStudent(username, password);

        if (result.success) {
            Session.login(
                    result.id,
                    result.username,
                    result.fullName,
                    result.studentId,
                    result.strand,
                    result.role
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Welcome, " + result.fullName + "!\nStrand: " + result.strand,
                    "Login successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            app.showDashboard();

        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid student username or password.",
                    "Login failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void handleTeacherLogin(String username, String password) {
        UserHandler.AuthResult result = UserHandler.authenticateTeacher(username, password);

        if (result.success) {
            Session.login(
                    result.id,
                    result.username,
                    result.fullName,
                    result.studentId,
                    result.strand,
                    result.role
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Welcome, " + result.fullName + "!\nTeacher/Admin access granted.",
                    "Login successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            app.showAdminDashboard();

        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid teacher/admin username or password.",
                    "Login failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}