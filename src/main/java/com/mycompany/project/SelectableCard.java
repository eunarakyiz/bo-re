package com.mycompany.project;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * A clickable card that highlights on hover and can show a persistent
 * "selected" outline — used for the strand and item tiles in the Borrow
 * wizard's grids.
 */
public class SelectableCard extends JPanel {

    private boolean hover = false;
    private boolean selected = false;
    private boolean disabledState = false;

    public SelectableCard() {
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!disabledState) {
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

    public void setSelectedState(boolean selected) {
        this.selected = selected;
        repaint();
    }

    public void setDisabledState(boolean disabled) {
        this.disabledState = disabled;
        setCursor(Cursor.getPredefinedCursor(disabled ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
        repaint();
    }

    /** Registers the click action; ignored while setDisabledState(true). */
    public void onClick(Runnable action) {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!disabledState) {
                    action.run();
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (selected) {
            g2.setColor(new Color(255, 153, 204, 30));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.setColor(UITheme.ACCENT_SOFT);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
        } else if (hover && !disabledState) {
            g2.setColor(new Color(255, 255, 255, 15));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}