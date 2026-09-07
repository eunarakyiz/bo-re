package com.mycompany.project;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

/**
 * Root background for the app window: draws a scene image if one is found on
 * the classpath, otherwise falls back to a warm gradient + vignette so the
 * app still looks intentional without the asset.
 * <p>
 * To use your own artwork, put a file at
 * {@code src/main/resources/resources/bg_classroom.jpg} (or wherever your
 * build copies classpath resources) — no code changes needed, this class
 * picks it up automatically.
 */
public class BackgroundPanel extends JPanel {

    private static final String IMAGE_RESOURCE = "/resources/bg_classroom.jpg";
    private static final int DEFAULT_CORNER_ARC = 28;

    private final Image backgroundImage;
    private int cornerArc = DEFAULT_CORNER_ARC;

    public BackgroundPanel() {
        setOpaque(false);
        backgroundImage = loadBackgroundImage();
    }

    /** Call with 0 when the window fills the whole screen (no visible corner to round). */
    public void setCornerArc(int arc) {
        this.cornerArc = arc;
        repaint();
    }

    // The window is per-pixel translucent (for the rounded corners), and this
    // panel is non-opaque so the transparent corners show through. That
    // combination means Swing's normal "only repaint the dirty rectangle"
    // optimization causes visible ghosting — e.g. hovering one button repaints
    // just that button's small region without re-compositing everything else
    // underneath, so other buttons appear to vanish. Forcing every repaint
    // request in this subtree to repaint the *whole* panel fixes that; it's
    // a standard workaround for translucent Swing windows.
    @Override
    public void repaint(long tm, int x, int y, int width, int height) {
        super.repaint(tm, 0, 0, getWidth(), getHeight());
    }

    private static Image loadBackgroundImage() {
        URL url = BackgroundPanel.class.getResource(IMAGE_RESOURCE);
        if (url == null) {
            return null;
        }
        return new ImageIcon(url).getImage();
    }

    @Override
    protected void paintComponent(Graphics g) {
        int w = getWidth();
        int h = getHeight();

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setClip(new RoundRectangle2D.Double(0, 0, w, h, cornerArc, cornerArc));

        if (backgroundImage != null) {
            g2.drawImage(backgroundImage, 0, 0, w, h, this);
            g2.setColor(new Color(0, 0, 0, 60));
            g2.fillRect(0, 0, w, h);
        } else {
            paintFallbackGradient(g2, w, h);
        }

        g2.setClip(null);
        g2.setColor(UITheme.WINDOW_BORDER);
        g2.setStroke(new BasicStroke(4f));
        g2.drawRoundRect(2, 2, w - 4, h - 4, cornerArc, cornerArc);

        g2.dispose();
        super.paintComponent(g);
    }

    private void paintFallbackGradient(Graphics2D g2, int w, int h) {
        java.awt.GradientPaint gp = new java.awt.GradientPaint(
                0, 0, new Color(250, 232, 201),
                w, h, new Color(70, 48, 46));
        g2.setPaint(gp);
        g2.fillRect(0, 0, w, h);

        RadialGradientPaint vignette = new RadialGradientPaint(
                new Point2D.Float(w / 2f, h / 2f),
                Math.max(w, h) * 0.8f,
                new float[]{0f, 1f},
                new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 120)});
        g2.setPaint(vignette);
        g2.fillRect(0, 0, w, h);
    }
}