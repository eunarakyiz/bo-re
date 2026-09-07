package com.mycompany.project;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * The student dashboard shown right after a Student logs in: BORROWED ITEMS,
 * RETURNED ITEMS, ALL LOGS, RESET PASSWORD, and LOG OUT.
 */
public class DashboardPanel extends JPanel {

    private final BoreApp app;
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel content = new JPanel(contentLayout);
    private final Sidebar sidebar;
    private final JLabel welcomeLabel;

    private final BorrowedItemsPanel borrowedItemsPanel = new BorrowedItemsPanel();
    private final ReturnedItemsPanel returnedItemsPanel = new ReturnedItemsPanel();
    private final AllLogsPanel allLogsPanel = new AllLogsPanel();
    private final ResetPasswordPanel resetPasswordPanel = new ResetPasswordPanel();

    public DashboardPanel(BoreApp app) {
        this.app = app;
        setOpaque(false);
        setLayout(new GridBagLayout());

        GlassPanel card = new GlassPanel(new BorderLayout(0, 18));
        card.setPreferredSize(new Dimension(780, 500));
        card.setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));

        welcomeLabel = new JLabel();
        welcomeLabel.setFont(UITheme.scriptFont(22));
        welcomeLabel.setForeground(Color.WHITE);
        card.add(welcomeLabel, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);

        sidebar = new Sidebar(this::showTab);
        sidebar.addTab("BORROWED ITEMS", "BORROWED");
        sidebar.addTab("RETURNED ITEMS", "RETURNED");
        sidebar.addTab("ALL LOGS", "LOGS");
        sidebar.addTab("RESET PASSWORD", "RESET");
        sidebar.addSpacer();
        sidebar.addAction("LOG OUT", this::onLogout);
        body.add(sidebar, BorderLayout.WEST);

        content.setOpaque(false);
        content.add(scrollable(borrowedItemsPanel), "BORROWED");
        content.add(scrollable(returnedItemsPanel), "RETURNED");
        content.add(scrollable(allLogsPanel), "LOGS");
        content.add(resetPasswordPanel, "RESET");
        body.add(content, BorderLayout.CENTER);

        card.add(body, BorderLayout.CENTER);
        add(card);
    }

    private JScrollPane scrollable(JPanel inner) {
        JScrollPane scroll = new JScrollPane(inner);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    /** Call each time the dashboard is shown so its data and greeting are fresh. */
    public void refresh() {
        welcomeLabel.setText("Welcome, " + Session.getFullName() + "!");
        showTab("BORROWED");
    }

    private void showTab(String key) {
        contentLayout.show(content, key);
        sidebar.setActive(key);
        app.setDefaultButton("RESET".equals(key) ? resetPasswordPanel.getSubmitButton() : null);

        switch (key) {
            case "BORROWED":
                borrowedItemsPanel.refresh();
                break;
            case "RETURNED":
                returnedItemsPanel.refresh();
                break;
            case "LOGS":
                allLogsPanel.refresh();
                break;
            default:
                break;
        }
    }

    private void onLogout() {
        Session.logout();
        app.showHome();
    }
}