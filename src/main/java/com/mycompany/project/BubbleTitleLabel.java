package com.mycompany.project;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import javax.swing.JComponent;

/**
 * Renders text as thick white-outlined, pink-filled "bubble" letters, like a
 * game-title logo. Pure custom painting (fill + stroke over a glyph outline)
 * so it doesn't depend on any particular font being installed for the effect
 * to read as intended.
 */
public class BubbleTitleLabel extends JComponent {

    private final String text;
    private final int fontSize;

    public BubbleTitleLabel(String text, int fontSize) {
        this.text = text;
        this.fontSize = fontSize;
        setOpaque(false);
    }

    private Font titleFont() {
        return UITheme.titleFont(fontSize);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(titleFont());
        return new Dimension(fm.stringWidth(text) + 60, fontSize + 50);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Font font = titleFont();
        FontRenderContext frc = g2.getFontRenderContext();
        GlyphVector gv = font.createGlyphVector(frc, text);
        Shape outline = gv.getOutline();

        Rectangle bounds = outline.getBounds();
        int x = (getWidth() - bounds.width) / 2 - bounds.x;
        int y = (getHeight() - bounds.height) / 2 - bounds.y;
        g2.translate(x, y);

        // drop shadow
        g2.translate(4, 6);
        g2.setColor(UITheme.BUBBLE_SHADOW);
        g2.fill(outline);
        g2.translate(-4, -6);

        // thick white outline
        g2.setColor(java.awt.Color.WHITE);
        g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(outline);

        // pink fill on top
        g2.setColor(UITheme.BUBBLE_FILL);
        g2.fill(outline);

        g2.dispose();
    }
}