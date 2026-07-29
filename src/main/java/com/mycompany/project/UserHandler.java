package com.mycompany.project;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Handles authentication lookups against the "users" table.
 * Role is stored as either 'STUDENT' or 'TEACHER_ADMIN'.
 */
public class UserHandler {

    /**
     * Result of an authentication attempt: whether it succeeded, and
     * (on success) the user's display name for greeting/session use.
     */
    public static class AuthResult {
        public final boolean success;
        public final String fullName;

        public AuthResult(boolean success, String fullName) {
            this.success = success;
            this.fullName = fullName;
        }
    }

    private static final AuthResult FAILURE = new AuthResult(false, null);

    public static AuthResult authenticateStudent(String username, String password) {
        return authenticate(username, password, "STUDENT");
    }

    public static AuthResult authenticateTeacher(String username, String password) {
        return authenticate(username, password, "TEACHER_ADMIN");
    }

    /**
     * Result of a registration attempt: whether it succeeded, and a
     * message explaining why it failed (e.g. username already taken).
     */
    public static class RegisterResult {
        public final boolean success;
        public final String message;

        public RegisterResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    /**
     * Creates a new user account. role must be exactly "STUDENT" or
     * "TEACHER_ADMIN" to match the ENUM in the users table.
     */
    public static RegisterResult registerUser(String username, String password,
                                               String fullName, String role) {

        String checkSql = "SELECT id FROM users WHERE username = ?";
        String insertSql = "INSERT INTO users (username, password_hash, full_name, role) "
                          + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseHandler.getConnection()) {

            // Make sure the username isn't already taken.
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, username);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        return new RegisterResult(false, "That username is already taken.");
                    }
                }
            }

            // Insert the new account with a hashed password.
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, username);
                insertStmt.setString(2, PasswordUtil.hash(password));
                insertStmt.setString(3, fullName);
                insertStmt.setString(4, role);
                insertStmt.executeUpdate();
            }

            return new RegisterResult(true, "Account created successfully.");

        } catch (SQLException e) {
            java.util.logging.Logger.getLogger(UserHandler.class.getName())
                    .log(java.util.logging.Level.SEVERE, "Registration query failed", e);
            return new RegisterResult(false, "A database error occurred. Please try again.");
        }
    }

    private static AuthResult authenticate(String username, String password, String role) {
        String sql = "SELECT full_name, password_hash FROM users WHERE username = ? AND role = ?";

        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, role);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    String enteredHash = PasswordUtil.hash(password);
                    if (storedHash.equalsIgnoreCase(enteredHash)) {
                        return new AuthResult(true, rs.getString("full_name"));
                    }
                }
            }
        } catch (SQLException e) {
            java.util.logging.Logger.getLogger(UserHandler.class.getName())
                    .log(java.util.logging.Level.SEVERE, "Authentication query failed", e);
        }

        // Either the username/role wasn't found, the password didn't match,
        // or a SQL error occurred — all treated as a failed login.
        return FAILURE;
    }
}