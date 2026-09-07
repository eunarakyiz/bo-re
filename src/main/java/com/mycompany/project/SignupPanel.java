package com.mycompany.project;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Sign-up card. Students only — there is exactly one Teacher/Admin account
 * for the whole app (see {@link UserHandler#ensureDefaultAdmin()}), so
 * there's no role picker here anymore.
 */
public class SignupPanel extends JPanel {

    private final BoreApp app;
    private final JTextField usernameField;
    private final JTextField fullNameField;
    private final JPasswordField passwordField;
    private final JTextField studentIdField;
    private final JComboBox<String> strandBox;
    private final PillButton signupBtn;

    public SignupPanel(BoreApp app) {
        this.app = app;
        setOpaque(false);
        setLayout(new GridBagLayout());

        GlassPanel card = new GlassPanel(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(30, 48, 30, 48));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        JLabel title = new JLabel("Create a Student Account");
        title.setFont(UITheme.scriptFont(24));
        title.setForeground(Color.WHITE);
        card.add(title, c);
        c.gridwidth = 1;

        int row = 1;

        c.gridy = row;
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        card.add(whiteLabel("USERNAME:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        usernameField = UITheme.styledTextField(16);
        card.add(usernameField, c);
        row++;

        c.gridy = row;
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        card.add(whiteLabel("NAME:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        fullNameField = UITheme.styledTextField(16);
        card.add(fullNameField, c);
        row++;

        c.gridy = row;
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        card.add(whiteLabel("PASSWORD:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        passwordField = UITheme.styledPasswordField(16);
        card.add(passwordField, c);
        row++;

        c.gridy = row;
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        card.add(whiteLabel("STUDENT ID:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        studentIdField = UITheme.styledTextField(16);
        card.add(studentIdField, c);
        row++;

        c.gridy = row;
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        card.add(whiteLabel("STRAND:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        strandBox = UITheme.styledComboBox(new String[]{"ICT", "EIM", "HE", "CAREGIVING"});
        card.add(strandBox, c);
        row++;

        c.gridy = row;
        c.gridx = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(20, 8, 6, 8);
        signupBtn = new PillButton("SIGN UP");
        signupBtn.addActionListener(this::onSignup);
        card.add(signupBtn, c);
        row++;

        c.gridy = row;
        c.insets = new Insets(4, 8, 6, 8);
        JButton loginLink = linkButton("Already have an account? Log in");
        loginLink.addActionListener(e -> app.showLogin());
        card.add(loginLink, c);

        add(card);
    }

    /** Used by BoreApp to make this the window's default (Enter-triggers) button while this screen is shown. */
    public PillButton getSignupButton() {
        return signupBtn;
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

    private void onSignup(ActionEvent evt) {
        String username = usernameField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String strand = (String) strandBox.getSelectedItem();
        String studentId = studentIdField.getText().trim();

        if (studentId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Student ID is required.");
            return;
        }

        if (username.isEmpty() || fullName.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields.",
                    "Missing information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this,
                    "Password must be at least 6 characters.",
                    "Weak password",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        UserHandler.RegisterResult result =
                UserHandler.registerUser(username, password, fullName, studentId, strand, "STUDENT");

        if (result.success) {
            JOptionPane.showMessageDialog(this,
                    "Account created! You can now log in.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            app.showLogin();
            javax.swing.SwingUtilities.invokeLater(app::showTutorial);
        } else {
            JOptionPane.showMessageDialog(this,
                    result.message,
                    "Registration failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}