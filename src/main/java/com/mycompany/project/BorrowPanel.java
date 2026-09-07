package com.mycompany.project;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Borrow card. Hosts the existing {@link BorrowFlowPanel} the same way the
 * original Borrow.java did, just inside the shared single window instead of
 * its own JFrame.
 */
public class BorrowPanel extends JPanel {

    private BorrowFlowPanel borrowFlowPanel;

    public BorrowPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(28, 40, 28, 40));
    }

    /** Rebuilds the borrow flow — call each time the card is shown so it starts fresh. */
    public void refreshFlow(JFrame owner) {
        removeAll();
        borrowFlowPanel = new BorrowFlowPanel(owner);
        add(borrowFlowPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
}