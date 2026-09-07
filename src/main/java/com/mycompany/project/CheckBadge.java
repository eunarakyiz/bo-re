package com.mycompany.project;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/** A circular pink-outlined checkmark badge, shown on the Borrow wizard's success screen. */
public class CheckBadge extends JComponent {

    public CheckBadge(int size) {
        setPreferredSize(new Dimension(size, size));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        int w = getWidth();
        int h = getHeight();

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new java.awt.Color(255, 153, 204, 45));
        g2.fillOval(0, 0, w, h);
        g2.setColor(UITheme.ACCENT_SOFT);
        g2.setStroke(new BasicStroke(1.6f));
        g2.drawOval(1, 1, w - 2, h - 2);

        g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int x1 = (int) (w * 0.28), y1 = (int) (h * 0.52);
        int x2 = (int) (w * 0.44), y2 = (int) (h * 0.68);
        int x3 = (int) (w * 0.74), y3 = (int) (h * 0.34);
        g2.drawLine(x1, y1, x2, y2);
        g2.drawLine(x2, y2, x3, y3);

        g2.dispose();
    }
}