package com.mycompany.project;

import javax.swing.*;
import java.awt.*;

/**
 * Sign-up screen. This class is written by hand (not through the NetBeans
 * Form Designer), so every part of it -- layout included -- is normal,
 * freely-editable Java code. No "do not modify" generated block here.
 */
public class Register extends JFrame {

    private JTextField txtUsername;
    private JTextField txtFullName;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;
    private JComboBox<String> comboRole;
    private JButton btnRegister;
    private JButton btnBackToLogin;

    public Register() {
        setTitle("BO-RE — Create Account");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(400, 380);
        setLocationRelativeTo(null);
        setResizable(false);

        buildUI();
    }

    private void buildUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(255, 204, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Create Account", SwingConstants.CENTER);
        title.setFont(new Font("Segoe Script", Font.BOLD, 26));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);
        gbc.gridwidth = 1;

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        txtFullName = new JTextField(15);
        panel.add(txtFullName, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        txtUsername = new JTextField(15);
        panel.add(txtUsername, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        txtPassword = new JPasswordField(15);
        panel.add(txtPassword, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Confirm Password:"), gbc);
        gbc.gridx = 1;
        txtConfirmPassword = new JPasswordField(15);
        panel.add(txtConfirmPassword, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        comboRole = new JComboBox<>(new String[] { "Student", "Teacher / Admin" });
        panel.add(comboRole, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        btnRegister = new JButton("SIGN UP");
        btnRegister.addActionListener(e -> onRegister());
        panel.add(btnRegister, gbc);

        gbc.gridy++;
        btnBackToLogin = new JButton("Back to Login");
        btnBackToLogin.addActionListener(e -> onBackToLogin());
        panel.add(btnBackToLogin, gbc);

        setContentPane(panel);
    }

    private void onRegister() {
        String fullName = txtFullName.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String confirmPassword = new String(txtConfirmPassword.getPassword());
        String selectedRole = (String) comboRole.getSelectedItem();

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields.",
                    "Missing information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                    "Passwords do not match.",
                    "Password mismatch",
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

        // Map the dropdown label to the ENUM value stored in the database.
        String role = "Student".equals(selectedRole) ? "STUDENT" : "TEACHER_ADMIN";

        UserHandler.RegisterResult result = UserHandler.registerUser(username, password, fullName, role);

        if (result.success) {
            JOptionPane.showMessageDialog(this,
                    "Account created! You can now log in.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            onBackToLogin();
        } else {
            JOptionPane.showMessageDialog(this,
                    result.message,
                    "Registration failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onBackToLogin() {
        new Login().setVisible(true);
        this.dispose();
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new Register().setVisible(true));
    }
}
