package com.mycompany.project;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

/**
 * A rounded, dark, semi-transparent "glass" button — the LOG IN / CONTINUE /
 * SIGN UP style buttons in the mock-up. Custom-painted so it works the same
 * regardless of look-and-feel.
 */
public class PillButton extends JButton {

    private boolean hover = false;
    private final boolean wide;

    public PillButton(String text) {
        this(text, true);
    }

    /** wide=false gives a compact button sized to its text, for use inside list rows. */
    public PillButton(String text, boolean wide) {
        super(text.toUpperCase());
        this.wide = wide;
        setFont(UITheme.uiBoldFont(wide ? 15 : 12));
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(hover ? UITheme.PILL_BG_HOVER : UITheme.PILL_BG);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        if (!wide) {
            return new Dimension(d.width + 28, 32);
        }
        return new Dimension(Math.max(d.width + 60, 260), 46);
    }
}