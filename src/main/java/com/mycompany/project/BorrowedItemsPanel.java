package com.mycompany.project;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Shows the logged-in student's currently-borrowed items, each with a
 * RETURN button that calls {@link ItemHandler#returnItem(int)}.
 */
public class BorrowedItemsPanel extends JPanel {

    public BorrowedItemsPanel() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    public void refresh() {
        removeAll();

        List<ItemHandler.BorrowRecord> records = ItemHandler.getBorrowedItems(Session.getUserId());

        if (records.isEmpty()) {
            add(DashboardUI.emptyLabel("You have no borrowed items."));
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
        GlassPanel row = DashboardUI.row(new BorderLayout(12, 0));

        row.add(DashboardUI.htmlLabel(
                "<b>" + DashboardUI.escape(r.itemName) + "</b> &times; " + r.quantity
                        + "<br><span style='color:#cccccc;'>Borrowed " + r.borrowDate
                        + " &nbsp;|&nbsp; Due " + r.expectedReturn + "</span>"
        ), BorderLayout.CENTER);

        PillButton returnBtn = new PillButton("RETURN", false);
        returnBtn.setPreferredSize(new Dimension(110, 34));
        returnBtn.addActionListener(e -> onReturnClicked(r));
        row.add(returnBtn, BorderLayout.EAST);

        return row;
    }

    private void onReturnClicked(ItemHandler.BorrowRecord r) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Return \"" + r.itemName + "\" (x" + r.quantity + ")?",
                "Confirm Return",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        ItemHandler.BorrowResult result = ItemHandler.returnItem(r.id);

        JOptionPane.showMessageDialog(this, result.message,
                result.success ? "Success" : "Return failed",
                result.success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

        if (result.success) {
            refresh();
        }
    }
}