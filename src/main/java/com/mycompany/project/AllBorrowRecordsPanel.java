package com.mycompany.project;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Admin screen: every borrow/return record system-wide, with a FORCE RETURN
 * action on anything still marked BORROWED (e.g. for lost/overdue items or
 * on a student's behalf).
 */
public class AllBorrowRecordsPanel extends JPanel {

    public AllBorrowRecordsPanel() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    public void refresh() {
        removeAll();

        List<ItemHandler.AdminBorrowRecord> records = ItemHandler.getAllBorrowRecordsSystemWide();

        if (records.isEmpty()) {
            add(DashboardUI.emptyLabel("No borrow activity yet."));
        } else {
            for (ItemHandler.AdminBorrowRecord r : records) {
                add(buildRow(r));
                add(Box.createVerticalStrut(8));
            }
        }

        revalidate();
        repaint();
    }

    private JPanel buildRow(ItemHandler.AdminBorrowRecord r) {
        GlassPanel row = DashboardUI.row(new BorderLayout(12, 0));

        boolean returned = "RETURNED".equalsIgnoreCase(r.status);
        String badgeColor = returned ? "#8fd19e" : "#ffcf7a";

        row.add(DashboardUI.htmlLabel(
                "<b>" + DashboardUI.escape(r.itemName) + "</b> &times; " + r.quantity
                        + " &nbsp; <span style='color:" + badgeColor + ";'>[" + r.status + "]</span>"
                        + "<br><span style='color:#cccccc;'>"
                        + DashboardUI.escape(r.fullName) + " (" + DashboardUI.escape(r.username) + ")"
                        + " &nbsp;|&nbsp; Borrowed " + r.borrowDate
                        + " &nbsp;|&nbsp; Due " + r.expectedReturn
                        + (returned ? " &nbsp;|&nbsp; Returned " + r.actualReturn : "")
                        + "</span>"
        ), BorderLayout.CENTER);

        if (!returned) {
            PillButton forceReturn = new PillButton("FORCE RETURN", false);
            forceReturn.addActionListener(e -> onForceReturn(r));
            row.add(forceReturn, BorderLayout.EAST);
        }

        return row;
    }

    private void onForceReturn(ItemHandler.AdminBorrowRecord r) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Mark \"" + r.itemName + "\" (borrowed by " + r.fullName + ") as returned?",
                "Confirm Force Return",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        ItemHandler.BorrowResult result = ItemHandler.returnItem(r.id);

        JOptionPane.showMessageDialog(this, result.message,
                result.success ? "Success" : "Failed",
                result.success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

        if (result.success) {
            refresh();
        }
    }
}