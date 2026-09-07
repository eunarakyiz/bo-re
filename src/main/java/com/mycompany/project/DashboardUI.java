package com.mycompany.project;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.LayoutManager;
import javax.swing.BorderFactory;
import javax.swing.JLabel;

/**
 * Small shared helpers for the row-list panels (borrowed items, users,
 * inventory, logs, etc.) used by both dashboards — avoids repeating the same
 * row-styling/escaping boilerplate in every panel class.
 */
public final class DashboardUI {

    private DashboardUI() {
    }

    /** A translucent rounded row container, sized to sit in a BoxLayout list. */
    public static GlassPanel row(LayoutManager layout) {
        GlassPanel row = new GlassPanel(layout);
        row.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return row;
    }

    public static JLabel emptyLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(255, 255, 255, 190));
        l.setFont(UITheme.uiFont(13));
        return l;
    }

    public static JLabel htmlLabel(String html) {
        // The color is set inline in the HTML (not just via setForeground) because
        // Nimbus (installed at startup) can ignore a JLabel's foreground color for
        // HTML content and default it to black, making text invisible on a dark row.
        JLabel l = new JLabel("<html><body style='color:#ffffff;'>" + html + "</body></html>");
        l.setForeground(Color.WHITE);
        l.setFont(UITheme.uiFont(13));
        return l;
    }

    public static JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.scriptFont(22));
        l.setForeground(Color.WHITE);
        return l;
    }

    public static String escape(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}