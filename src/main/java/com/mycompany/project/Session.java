package com.mycompany.project;

import javax.swing.JOptionPane;
import java.awt.Component;

/**
 * Tracks who is currently logged in, so screens like Borrow/Return can
 * check before letting the user proceed. This is a simple static holder
 * since the whole app runs in a single JVM/session at a time.
 */
public class Session {

    private static String username;
    private static String fullName;
    private static String role; // "STUDENT" or "TEACHER_ADMIN"

    private Session() {
    }

    public static void login(String username, String fullName, String role) {
        Session.username = username;
        Session.fullName = fullName;
        Session.role = role;
    }

    public static void logout() {
        username = null;
        fullName = null;
        role = null;
    }

    public static boolean isLoggedIn() {
        return username != null;
    }

    public static String getUsername() {
        return username;
    }

    public static String getFullName() {
        return fullName;
    }

    public static String getRole() {
        return role;
    }

    /**
     * Checks login status and, if the user isn't logged in, shows a
     * blocking dialog and returns false. Use this at the top of any
     * action that should require login:
     *
     *   if (!Session.requireLogin(this)) {
     *       return;
     *   }
     */
    public static boolean requireLogin(Component parent) {
        if (!isLoggedIn()) {
            JOptionPane.showMessageDialog(parent,
                    "You need to log in first to do that.",
                    "Login required",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
}