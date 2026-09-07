package com.mycompany.project;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

/** Read-only list of the logged-in student's returned items. */
public class ReturnedItemsPanel extends JPanel {

    public ReturnedItemsPanel() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    public void refresh() {
        removeAll();

        List<ItemHandler.BorrowRecord> records = ItemHandler.getReturnedItems(Session.getUserId());

        if (records.isEmpty()) {
            add(DashboardUI.emptyLabel("You haven't returned anything yet."));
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

        row.add(DashboardUI.htmlLabel(
                "<b>" + DashboardUI.escape(r.itemName) + "</b> &times; " + r.quantity
                        + "<br><span style='color:#cccccc;'>Borrowed " + r.borrowDate
                        + " &nbsp;|&nbsp; Returned "
                        + (r.actualReturn != null ? r.actualReturn : "-") + "</span>"
        ), BorderLayout.CENTER);

        return row;
    }
}