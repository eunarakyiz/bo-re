package com.mycompany.project;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.plaf.basic.BasicComboBoxUI;

/**
 * Minimal dark, rounded look for JComboBox so role/strand dropdowns match the
 * glass-card theme instead of the platform's default white/gray combo box.
 */
public class DarkComboBoxUI extends BasicComboBoxUI {

    @Override
    protected JButton createArrowButton() {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                int cx = w / 2;
                int cy = h / 2;
                g2.setColor(UITheme.TEXT_DARK);
                int[] xs = {cx - 5, cx + 5, cx};
                int[] ys = {cy - 3, cy - 3, cy + 4};
                g2.fillPolygon(xs, ys, 3);
                g2.dispose();
            }
        };
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        return button;
    }

    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(UITheme.COMBO_BG);
        g2.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 12, 12);
        g2.dispose();
    }

    @Override
    public void installUI(javax.swing.JComponent c) {
        super.installUI(c);
        listBox.setBackground(UITheme.COMBO_BG);
        listBox.setForeground(UITheme.TEXT_DARK);
        listBox.setSelectionBackground(UITheme.ACCENT_SOFT);
        listBox.setSelectionForeground(java.awt.Color.WHITE);
    }
}