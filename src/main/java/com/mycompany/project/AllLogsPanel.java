package com.mycompany.project;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

/** Read-only, full borrow/return history for the logged-in student. */
public class AllLogsPanel extends JPanel {

    public AllLogsPanel() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    public void refresh() {
        removeAll();

        List<ItemHandler.BorrowRecord> records = ItemHandler.getAllLogs(Session.getUserId());

        if (records.isEmpty()) {
            add(DashboardUI.emptyLabel("No activity yet."));
        } else {
            for (ItemHandler.BorrowRecord r : records) {
                add(buildRow(r));
                add(Box.createVerticalStrut(8));
            }
        }

        revalidate();
        repaint();
    }

    private JPanel buildRow(ItemHandler.BorrowRecord r) {
        GlassPanel row = DashboardUI.row(new BorderLayout());

        boolean returned = "RETURNED".equalsIgnoreCase(r.status);
        String badgeColor = returned ? "#8fd19e" : "#ffcf7a";

        row.add(DashboardUI.htmlLabel(
                "<b>" + DashboardUI.escape(r.itemName) + "</b> &times; " + r.quantity
                        + " &nbsp; <span style='color:" + badgeColor + ";'>[" + r.status + "]</span>"
                        + "<br><span style='color:#cccccc;'>Borrowed " + r.borrowDate
                        + " &nbsp;|&nbsp; Due " + r.expectedReturn
                        + (returned ? " &nbsp;|&nbsp; Returned " + r.actualReturn : "") + "</span>"
        ), BorderLayout.CENTER);

        return row;
    }
}