package com.mycompany.project;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Vertical nav sidebar used by both the student and admin dashboards.
 * Tabs added with {@link #addTab} are tracked for active-highlighting;
 * {@link #addAction} adds a plain clickable row (e.g. LOG OUT) that isn't
 * part of the tab set.
 */
public class Sidebar extends JPanel {

    /** Called when a tab row is clicked, with the key passed to addTab. */
    public interface TabListener {
        void onTabSelected(String key);
    }

    private final Map<String, SidebarItem> items = new LinkedHashMap<>();
    private final TabListener listener;

    public Sidebar(TabListener listener) {
        this.listener = listener;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 22));
    }

    public void addTab(String label, String key) {
        SidebarItem item = new SidebarItem(label);
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                setActive(key);
                listener.onTabSelected(key);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                item.setHover(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                item.setHover(false);
            }
        });
        items.put(key, item);
        add(item);
        add(Box.createVerticalStrut(6));
    }

    public void addSpacer() {
        add(Box.createVerticalGlue());
    }

    public void addAction(String label, Runnable action) {
        SidebarItem item = new SidebarItem(label);
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                item.setHover(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                item.setHover(false);
            }
        });
        add(item);
    }

    public void setActive(String key) {
        for (Map.Entry<String, SidebarItem> e : items.entrySet()) {
            e.getValue().setActive(e.getKey().equals(key));
        }
    }

    private static class SidebarItem extends JPanel {
        private boolean active = false;
        private boolean hover = false;

        SidebarItem(String text) {
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(220, 42));
            setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel label = new JLabel(text);
            label.setFont(UITheme.uiBoldFont(13));
            label.setForeground(Color.WHITE);
            add(label, BorderLayout.WEST);
        }

        void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        void setHover(boolean hover) {
            this.hover = hover;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (active || hover) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(active ? UITheme.PILL_BG_HOVER : UITheme.PILL_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}