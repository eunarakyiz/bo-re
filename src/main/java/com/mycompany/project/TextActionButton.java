package com.mycompany.project;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

/**
 * A plain text action button (CANCEL / CONTINUE / CONFIRM style) — serif,
 * bold, underlines on hover, no background or border. Distinct from
 * PillButton on purpose: this matches the Borrow wizard's mock-up, which
 * uses plain text links for its action bar rather than filled pill buttons.
 */
public class TextActionButton extends JButton {

    private static final Color DISABLED_COLOR = new Color(255, 255, 255, 60);

    private boolean hover = false;
    private final boolean primary;

    public TextActionButton(String text, boolean primary) {
        super(text.toUpperCase());
        this.primary = primary;
        setFont(UITheme.serifTitleFont(17));
        setForeground(primary ? UITheme.ACCENT_SOFT : Color.WHITE);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    hover = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setForeground(enabled ? (primary ? UITheme.ACCENT_SOFT : Color.WHITE) : DISABLED_COLOR);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(getFont());

        FontMetrics fm = g2.getFontMetrics();
        String text = getText();
        int x = 4;
        int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;

        g2.setColor(getForeground());
        g2.drawString(text, x, y);

        if (hover && isEnabled()) {
            int textWidth = fm.stringWidth(text);
            g2.drawLine(x, y + 3, x + textWidth, y + 3);
        }

        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(getText()) + 16, fm.getHeight() + 14);
    }
}