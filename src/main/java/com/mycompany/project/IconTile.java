package com.mycompany.project;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * A rounded translucent tile containing a simple white line-art icon —
 * replaces the mock-up's SVGs, which Swing can't render directly. Icons are
 * chosen by matching keywords in the item's name, so it works with whatever
 * items actually exist in the database rather than a fixed hardcoded set.
 */
public class IconTile extends JComponent {

    public enum Kind { STRAND, ITEM, GENERIC }

    private final Kind kind;
    private final String name;

    public IconTile(Kind kind, String name, int size) {
        this.kind = kind;
        this.name = name;
        setPreferredSize(new Dimension(size, size));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        int w = getWidth();
        int h = getHeight();

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int arc = Math.max(10, w / 6);
        g2.setColor(UITheme.TILE_BG);
        g2.fillRoundRect(0, 0, w, h, arc, arc);
        g2.setColor(UITheme.TILE_BORDER);
        g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);

        double pad = w * 0.24;
        double s = (w - pad * 2) / 24.0;
        g2.translate(pad, pad);
        g2.scale(s, s);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke((float) (1.6 / s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        drawGlyph(g2, kind == Kind.STRAND ? strandGlyph(name) : itemGlyph(name));

        g2.dispose();
    }

    private static String strandGlyph(String strand) {
        if (strand == null) return "box";
        switch (strand.toUpperCase()) {
            case "ICT": return "ict";
            case "EIM": return "eim";
            case "CAREGIVING": return "care";
            case "HE": return "he";
            default: return "box";
        }
    }

    private static String itemGlyph(String name) {
        if (name == null) return "box";
        String n = name.toLowerCase();
        if (n.contains("laptop")) return "laptop";
        if (n.contains("project")) return "projector";
        if (n.contains("tablet")) return "tablet";
        if (n.contains("hdmi") || n.contains("cable")) return "hdmi";
        if (n.contains("calculat")) return "calculator";
        if (n.contains("cash") || n.contains("drawer")) return "cashbox";
        if (n.contains("ledger") || n.contains("book")) return "ledger";
        if (n.contains("scale") || n.contains("weigh")) return "scale";
        if (n.contains("first aid") || n.contains("firstaid")) return "firstaid";
        if (n.contains("baby") || n.contains("doll")) return "babydoll";
        if (n.contains("bottle")) return "bottle";
        if (n.contains("thermo")) return "thermo";
        if (n.contains("sewing") || n.contains("needle")) return "sewing";
        if (n.contains("iron")) return "iron";
        if (n.contains("apron")) return "apron";
        if (n.contains("tape") || n.contains("measur")) return "tape";
        if (n.contains("phone") || n.contains("cell")) return "phone";
        if (n.contains("charger") || n.contains("plug")) return "charger";
        if (n.contains("power bank") || n.contains("powerbank") || n.contains("battery")) return "battery";
        return "box";
    }

    private void drawGlyph(Graphics2D g, String glyph) {
        switch (glyph) {
            case "ict":
                g.drawOval(4, 4, 16, 16);
                g.drawLine(4, 12, 20, 12);
                g.drawLine(12, 4, 12, 20);
                g.drawArc(6, 5, 12, 6, 0, 180);
                g.drawArc(6, 13, 12, 6, 180, 180);
                break;
            case "eim":
                g.drawPolyline(new int[]{2, 6, 10, 14, 18, 22}, new int[]{12, 8, 11, 8, 12, 12}, 6);
                g.drawPolyline(new int[]{2, 6, 10, 14, 18, 22}, new int[]{12, 16, 13, 16, 12, 12}, 6);
                break;
            case "care":
                g.drawOval(9, 3, 6, 6);
                g.drawArc(4, 9, 16, 12, 0, 180);
                g.drawArc(2, 15, 20, 10, 0, 180);
                break;
            case "he":
                g.drawPolyline(new int[]{4, 12, 20}, new int[]{11, 4, 11}, 3);
                g.drawRect(6, 10, 12, 9);
                g.drawOval(14, 15, 2, 2);
                break;
            case "laptop":
                g.drawRoundRect(4, 5, 16, 10, 2, 2);
                g.drawPolygon(new int[]{2, 22, 20, 4}, new int[]{19, 19, 16, 16}, 4);
                break;
            case "projector":
                g.drawRoundRect(2, 8, 14, 8, 2, 2);
                g.drawOval(7, 10, 5, 5);
                g.drawPolygon(new int[]{16, 22, 22, 16}, new int[]{11, 9, 15, 13}, 4);
                break;
            case "tablet":
                g.drawRoundRect(6, 3, 12, 18, 2, 2);
                g.drawLine(11, 18, 13, 18);
                break;
            case "hdmi":
                g.drawRoundRect(3, 9, 6, 6, 2, 2);
                g.drawRoundRect(15, 9, 6, 6, 2, 2);
                g.drawLine(9, 12, 15, 12);
                break;
            case "calculator":
                g.drawRoundRect(5, 2, 14, 20, 2, 2);
                g.drawLine(8, 6, 16, 6);
                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 3; col++) {
                        g.drawOval(8 + col * 3, 10 + row * 3, 1, 1);
                    }
                }
                break;
            case "cashbox":
                g.drawRoundRect(2, 7, 20, 12, 2, 2);
                g.drawOval(10, 11, 4, 4);
                g.drawPolyline(new int[]{2, 5, 19, 22}, new int[]{7, 3, 3, 7}, 4);
                break;
            case "ledger":
                g.drawPolygon(new int[]{5, 16, 19, 19, 5}, new int[]{3, 3, 6, 21, 21}, 5);
                g.drawLine(16, 3, 16, 6);
                g.drawLine(16, 6, 19, 6);
                g.drawLine(8, 10, 16, 10);
                g.drawLine(8, 13, 16, 13);
                g.drawLine(8, 16, 13, 16);
                break;
            case "scale":
                g.drawLine(12, 3, 12, 21);
                g.drawLine(6, 21, 18, 21);
                g.drawLine(4, 7, 20, 7);
                g.drawArc(2, 7, 6, 6, 180, 180);
                g.drawArc(16, 7, 6, 6, 180, 180);
                break;
            case "firstaid":
                g.drawRoundRect(3, 7, 18, 13, 2, 2);
                g.drawRoundRect(9, 5, 6, 3, 1, 1);
                g.drawLine(12, 11, 12, 17);
                g.drawLine(9, 14, 15, 14);
                break;
            case "babydoll":
                g.drawOval(9, 3, 6, 6);
                g.drawArc(6, 12, 12, 14, 0, 180);
                g.drawLine(9, 12, 15, 12);
                break;
            case "bottle":
                g.drawRoundRect(9, 7, 6, 15, 2, 2);
                g.drawRect(10, 2, 4, 5);
                g.drawLine(9, 12, 15, 12);
                break;
            case "thermo":
                g.drawRoundRect(10, 3, 4, 12, 2, 2);
                g.drawOval(9, 14, 6, 6);
                g.drawLine(12, 7, 12, 15);
                break;
            case "sewing":
                g.drawOval(6, 6, 5, 5);
                g.drawLine(10, 10, 19, 19);
                g.drawOval(18, 18, 2, 2);
                break;
            case "iron":
                g.drawPolygon(new int[]{3, 15, 20, 21, 21, 18}, new int[]{18, 9, 9, 11, 15, 18}, 6);
                g.drawArc(8, 5, 8, 5, 0, 180);
                break;
            case "apron":
                g.drawPolygon(new int[]{8, 16, 15, 9}, new int[]{2, 2, 6, 6}, 4);
                g.drawPolygon(new int[]{6, 18, 16, 8}, new int[]{8, 8, 21, 21}, 4);
                break;
            case "tape":
                g.drawOval(3, 3, 18, 18);
                g.drawOval(9, 9, 6, 6);
                g.drawLine(12, 3, 12, 6);
                g.drawLine(18, 12, 21, 12);
                break;
            case "phone":
                g.drawRoundRect(7, 2, 10, 20, 3, 3);
                g.drawLine(10, 4, 14, 4);
                g.drawOval(11, 18, 2, 2);
                break;
            case "charger":
                g.drawRoundRect(8, 10, 8, 8, 2, 2);
                g.drawLine(10, 10, 10, 6);
                g.drawLine(14, 10, 14, 6);
                g.drawLine(12, 18, 12, 22);
                break;
            case "battery":
                g.drawRoundRect(3, 7, 16, 10, 2, 2);
                g.drawRect(19, 10, 2, 4);
                g.drawRect(6, 9, 8, 6);
                break;
            default:
                g.drawRoundRect(4, 4, 16, 16, 3, 3);
                g.drawLine(4, 12, 20, 12);
                break;
        }
    }
}