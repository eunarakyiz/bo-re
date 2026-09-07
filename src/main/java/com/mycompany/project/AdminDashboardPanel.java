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
 * The admin dashboard shown right after a Teacher/Admin logs in: MANAGE
 * USERS, MANAGE ITEMS, ALL BORROW RECORDS, RESET PASSWORD, and LOG OUT.
 */
public class AdminDashboardPanel extends JPanel {

    private final BoreApp app;
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel content = new JPanel(contentLayout);
    private final Sidebar sidebar;
    private final JLabel welcomeLabel;

    private final ManageUsersPanel manageUsersPanel = new ManageUsersPanel();
    private final ManageItemsPanel manageItemsPanel = new ManageItemsPanel();
    private final AllBorrowRecordsPanel allBorrowRecordsPanel = new AllBorrowRecordsPanel();
    private final ResetPasswordPanel resetPasswordPanel = new ResetPasswordPanel();

    public AdminDashboardPanel(BoreApp app) {
        this.app = app;
        setOpaque(false);
        setLayout(new GridBagLayout());

        GlassPanel card = new GlassPanel(new BorderLayout(0, 18));
        card.setPreferredSize(new Dimension(860, 540));
        card.setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));

        welcomeLabel = new JLabel();
        welcomeLabel.setFont(UITheme.scriptFont(22));
        welcomeLabel.setForeground(Color.WHITE);
        card.add(welcomeLabel, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);

        sidebar = new Sidebar(this::showTab);
        sidebar.addTab("MANAGE USERS", "USERS");
        sidebar.addTab("MANAGE ITEMS", "ITEMS");
        sidebar.addTab("ALL BORROW RECORDS", "RECORDS");
        sidebar.addTab("RESET PASSWORD", "RESET");
        sidebar.addSpacer();
        sidebar.addAction("LOG OUT", this::onLogout);
        body.add(sidebar, BorderLayout.WEST);

        content.setOpaque(false);
        content.add(scrollable(manageUsersPanel), "USERS");
        content.add(manageItemsPanel, "ITEMS"); // has its own scroll-free add-form + list
        content.add(scrollable(allBorrowRecordsPanel), "RECORDS");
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
        refresh("USERS");
    }

    /** Like {@link #refresh()}, but opens on the given tab instead of always defaulting to USERS. */
    public void refresh(String initialTab) {
        welcomeLabel.setText("Welcome, " + Session.getFullName() + " (Admin)");
        showTab(initialTab);
    }

    private void showTab(String key) {
        contentLayout.show(content, key);
        sidebar.setActive(key);

        switch (key) {
            case "USERS":
                app.setDefaultButton(null);
                manageUsersPanel.refresh();
                break;
            case "ITEMS":
                app.setDefaultButton(manageItemsPanel.getAddButton());
                manageItemsPanel.refresh();
                break;
            case "RECORDS":
                app.setDefaultButton(null);
                allBorrowRecordsPanel.refresh();
                break;
            case "RESET":
                app.setDefaultButton(resetPasswordPanel.getSubmitButton());
                break;
            default:
                app.setDefaultButton(null);
                break;
        }
    }

    private void onLogout() {
        Session.logout();
        app.showHome();
    }
}