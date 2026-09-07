package com.mycompany.project;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
        public final int id;
        public final String username;
        public final String fullName;
        public final String studentId;
        public final String strand;
        public final String role;

        public AuthResult(
                boolean success,
                int id,
                String username,
                String fullName,
                String studentId,
                String strand,
                String role) {

            this.success = success;
            this.id = id;
            this.username = username;
            this.fullName = fullName;
            this.studentId = studentId;
            this.strand = strand;
            this.role = role;
        }
    }

    private static final AuthResult FAILURE =
            new AuthResult(
                    false,
                    0,
                    null,
                    null,
                    null,
                    null,
                    null
            );

    public static AuthResult authenticateStudent(String username, String password) {
        return authenticate(username, password, "STUDENT");
    }

    public static AuthResult authenticateTeacher(String username, String password) {
        return authenticate(username, password, "TEACHER_ADMIN");
    }

    /**
     * Result of a registration/management attempt: whether it succeeded, and
     * a message explaining why it failed (e.g. username already taken).
     */
    public static class RegisterResult {
        public final boolean success;
        public final String message;

        public RegisterResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    /** One row of the users table — used by the admin "Manage Users" screen. */
    public static class UserRecord {
        public final int id;
        public final String username;
        public final String fullName;
        public final String studentId;
        public final String strand;
        public final String role;

        public UserRecord(int id, String username, String fullName,
                           String studentId, String strand, String role) {
            this.id = id;
            this.username = username;
            this.fullName = fullName;
            this.studentId = studentId;
            this.strand = strand;
            this.role = role;
        }
    }

    /**
     * Creates a new user account. role must be exactly "STUDENT" or
     * "TEACHER_ADMIN" to match the ENUM in the users table.
     */
    public static RegisterResult registerUser(

            String username,

            String password,

            String fullName,

            String studentId,

            String strand,

            String role) {

        String check =
                "SELECT id FROM users WHERE username=?";

        String insert =
                "INSERT INTO users(" +
                        "username," +
                        "password_hash," +
                        "full_name," +
                        "student_id," +
                        "strand," +
                        "role)" +
                        " VALUES(?,?,?,?,?,?)";

        try (

                Connection conn =
                        DatabaseHandler.getConnection()

        ) {

            PreparedStatement checkStmt =
                    conn.prepareStatement(check);

            checkStmt.setString(1, username);

            ResultSet rs =
                    checkStmt.executeQuery();

            if (rs.next()) {

                return new RegisterResult(
                        false,
                        "Username already exists."
                );

            }

            PreparedStatement insertStmt =
                    conn.prepareStatement(insert);

            insertStmt.setString(1, username);

            insertStmt.setString(
                    2,
                    PasswordUtil.hash(password));

            insertStmt.setString(3, fullName);

            insertStmt.setString(4, studentId);

            insertStmt.setString(5, strand);

            insertStmt.setString(6, role);

            insertStmt.executeUpdate();

            return new RegisterResult(
                    true,
                    "Registration successful."
            );

        } catch (SQLException ex) {

            ex.printStackTrace();

            return new RegisterResult(
                    false,
                    "Database error."
            );

        }

    }

    private static AuthResult authenticate(
            String username,
            String password,
            String role) {

        String sql =
                "SELECT * FROM users WHERE username=? AND role=?";

        try (
                Connection conn = DatabaseHandler.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {

            stmt.setString(1, username);
            stmt.setString(2, role);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {

                String storedHash = rs.getString("password_hash");

                if (storedHash.equalsIgnoreCase(
                        PasswordUtil.hash(password))) {

                    return new AuthResult(

                            true,

                            rs.getInt("id"),

                            rs.getString("username"),

                            rs.getString("full_name"),

                            rs.getString("student_id"),

                            rs.getString("strand"),

                            rs.getString("role")

                    );

                }

            }

        } catch (SQLException ex) {

            ex.printStackTrace();

        }

        return FAILURE;

    }

    // ---------- Password reset (student/admin dashboard) ----------

    public static RegisterResult resetPassword(int userId, String oldPassword, String newPassword) {

        String selectSQL = "SELECT password_hash FROM users WHERE id=?";
        String updateSQL = "UPDATE users SET password_hash=? WHERE id=?";

        try (Connection conn = DatabaseHandler.getConnection()) {

            PreparedStatement select = conn.prepareStatement(selectSQL);
            select.setInt(1, userId);
            ResultSet rs = select.executeQuery();

            if (!rs.next()) {
                return new RegisterResult(false, "User not found.");
            }

            String storedHash = rs.getString("password_hash");

            if (!storedHash.equalsIgnoreCase(PasswordUtil.hash(oldPassword))) {
                return new RegisterResult(false, "Current password is incorrect.");
            }

            PreparedStatement update = conn.prepareStatement(updateSQL);
            update.setString(1, PasswordUtil.hash(newPassword));
            update.setInt(2, userId);
            update.executeUpdate();

            return new RegisterResult(true, "Password updated successfully.");

        } catch (SQLException ex) {
            ex.printStackTrace();
            return new RegisterResult(false, "Database error.");
        }
    }

    /**
     * Self-service password reset from the Login screen, before the user is
     * logged in — restricted to STUDENT accounts only (see
     * {@link #ensureDefaultAdmin()}: the one Teacher/Admin account changes
     * its password from inside the Admin Dashboard instead).
     */
    public static RegisterResult resetPasswordForStudent(
            String username, String oldPassword, String newPassword) {

        String selectSQL = "SELECT id,password_hash FROM users WHERE username=? AND role='STUDENT'";
        String updateSQL = "UPDATE users SET password_hash=? WHERE id=?";

        try (Connection conn = DatabaseHandler.getConnection()) {

            PreparedStatement select = conn.prepareStatement(selectSQL);
            select.setString(1, username);
            ResultSet rs = select.executeQuery();

            if (!rs.next()) {
                return new RegisterResult(false, "No student account found with that username.");
            }

            String storedHash = rs.getString("password_hash");
            int userId = rs.getInt("id");

            if (!storedHash.equalsIgnoreCase(PasswordUtil.hash(oldPassword))) {
                return new RegisterResult(false, "Current password is incorrect.");
            }

            PreparedStatement update = conn.prepareStatement(updateSQL);
            update.setString(1, PasswordUtil.hash(newPassword));
            update.setInt(2, userId);
            update.executeUpdate();

            return new RegisterResult(true, "Password updated successfully. You can now log in.");

        } catch (SQLException ex) {
            ex.printStackTrace();
            return new RegisterResult(false, "Database error.");
        }
    }

    /**
     * Ensures exactly one Teacher/Admin account exists. Since Sign Up only
     * creates Students now, call this once at startup ({@link BoreApp}'s
     * constructor does) so there's always a way to log in as admin.
     * <p>
     * On first run (empty users table / no TEACHER_ADMIN row yet) this
     * creates username "admin" / password "admin123" — log in with that
     * once and change it immediately from the Admin Dashboard's Reset
     * Password tab.
     */
    public static void ensureDefaultAdmin() {

        String checkSQL = "SELECT id FROM users WHERE role='TEACHER_ADMIN' LIMIT 1";
        String insertSQL =
                "INSERT INTO users(username,password_hash,full_name,student_id,strand,role) "
                        + "VALUES(?,?,?,?,?,'TEACHER_ADMIN')";

        try (Connection conn = DatabaseHandler.getConnection()) {

            PreparedStatement check = conn.prepareStatement(checkSQL);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                return; // an admin account already exists
            }

            PreparedStatement insert = conn.prepareStatement(insertSQL);
            insert.setString(1, "admin");
            insert.setString(2, PasswordUtil.hash("admin123"));
            insert.setString(3, "Administrator");
            insert.setString(4, null);
            insert.setString(5, null);
            insert.executeUpdate();

            System.out.println(
                    "No admin account existed — created default admin (username: admin, "
                            + "password: admin123). Change this password from the Admin Dashboard.");

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // ---------- Admin: manage users ----------

    public static List<UserRecord> getAllUsers() {

        List<UserRecord> users = new ArrayList<>();

        String sql =
                "SELECT id,username,full_name,student_id,strand,role "
                        + "FROM users ORDER BY role, username";

        try (
                Connection conn = DatabaseHandler.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {
                users.add(new UserRecord(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("student_id"),
                        rs.getString("strand"),
                        rs.getString("role")
                ));
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        return users;
    }

    /** newRole must be exactly "STUDENT" or "TEACHER_ADMIN". */
    public static RegisterResult updateUserRole(int userId, String newRole) {

        String sql = "UPDATE users SET role=? WHERE id=?";

        try (
                Connection conn = DatabaseHandler.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, newRole);
            ps.setInt(2, userId);
            int rows = ps.executeUpdate();

            if (rows == 0) {
                return new RegisterResult(false, "User not found.");
            }

            return new RegisterResult(true, "Role updated.");

        } catch (SQLException ex) {
            ex.printStackTrace();
            return new RegisterResult(false, "Database error.");
        }
    }

    public static RegisterResult deleteUser(int userId) {

        String sql = "DELETE FROM users WHERE id=?";

        try (
                Connection conn = DatabaseHandler.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setInt(1, userId);
            int rows = ps.executeUpdate();

            if (rows == 0) {
                return new RegisterResult(false, "User not found.");
            }

            return new RegisterResult(true, "User deleted.");

        } catch (SQLException ex) {
            ex.printStackTrace();
            // Most likely a foreign-key conflict — the user still has borrow_records rows.
            return new RegisterResult(false,
                    "Could not delete user (they may still have borrow records).");
        }
    }
}