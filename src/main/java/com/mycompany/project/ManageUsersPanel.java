package com.mycompany.project;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Admin screen: lists every user and lets the admin delete a Student
 * account. There's exactly one Teacher/Admin account for the whole app (see
 * {@link UserHandler#ensureDefaultAdmin()}), so there's no "promote to
 * admin" action here — that would create a second one. The admin also can't
 * delete their own account here.
 */
public class ManageUsersPanel extends JPanel {

    public ManageUsersPanel() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    public void refresh() {
        removeAll();

        List<UserHandler.UserRecord> users = UserHandler.getAllUsers();

        if (users.isEmpty()) {
            add(DashboardUI.emptyLabel("No users found."));
        } else {
            for (UserHandler.UserRecord u : users) {
                add(buildRow(u));
                add(Box.createVerticalStrut(8));
            }
        }

        revalidate();
        repaint();
    }

    private JPanel buildRow(UserHandler.UserRecord u) {
        GlassPanel row = DashboardUI.row(new BorderLayout(12, 0));

        String extra = "STUDENT".equals(u.role)
                ? " &nbsp;|&nbsp; ID " + DashboardUI.escape(u.studentId) + " &nbsp;|&nbsp; " + DashboardUI.escape(u.strand)
                : "";

        row.add(DashboardUI.htmlLabel(
                "<b>" + DashboardUI.escape(u.fullName) + "</b> (" + DashboardUI.escape(u.username) + ")"
                        + "<br><span style='color:#cccccc;'>" + u.role + extra + "</span>"
        ), BorderLayout.CENTER);

        boolean isSelf = u.id == Session.getUserId();

        if (isSelf) {
            row.add(DashboardUI.emptyLabel("(you)"), BorderLayout.EAST);
        } else {
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            actions.setOpaque(false);

            PillButton delete = new PillButton("DELETE", false);
            delete.addActionListener(e -> onDelete(u));
            actions.add(delete);

            row.add(actions, BorderLayout.EAST);
        }

        return row;
    }

    private void onDelete(UserHandler.UserRecord u) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete user \"" + u.fullName + "\" (" + u.username + ")? This cannot be undone.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        UserHandler.RegisterResult result = UserHandler.deleteUser(u.id);

        JOptionPane.showMessageDialog(this, result.message,
                result.success ? "Success" : "Failed",
                result.success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

        if (result.success) {
            refresh();
        }
    }
}