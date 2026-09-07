package com.mycompany.project;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * The persistent top nav bar: logo on the left, HOME / ABOUT / BORROW /
 * RETURN text-links and a close (X) on the right, painted as a floating
 * gradient pill. Also doubles as the window's drag handle since the frame is
 * undecorated (no OS titlebar).
 */
public class NavBar extends JPanel {

    private final Map<String, JLabel> links = new LinkedHashMap<>();
    private String activeKey = "HOME";
    private Point dragOffset;

    public NavBar(BoreApp app) {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 18));
        setPreferredSize(new Dimension(100, 76));

        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        logo.setOpaque(false);
        JComponent icon = new LogoMark();
        JLabel word = new JLabel("BO-RE");
        word.setFont(UITheme.logoFont(16));
        word.setForeground(UITheme.ACCENT_SOFT);
        logo.add(icon);
        logo.add(word);
        add(logo, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 26, 0));
        right.setOpaque(false);
        right.add(navLink("HOME", app::showHome));
        right.add(navLink("ABOUT", app::showAbout));
        right.add(navLink("BORROW", app::onBorrow));
        right.add(navLink("RETURN", app::onReturn));
        right.add(actionLink("HELP", app::showTutorial));
        right.add(minimizeButton(app));
        right.add(maximizeButton(app));
        right.add(closeButton(app));
        add(right, BorderLayout.EAST);

        enableDragging(app);
        setActive("HOME");
    }

    private JLabel navLink(String text, Runnable action) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.uiBoldFont(13));
        label.setForeground(new Color(255, 255, 255, 190));
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                label.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!text.equals(activeKey)) {
                    label.setForeground(new Color(255, 255, 255, 190));
                }
            }
        });
        links.put(text, label);
        return label;
    }

    /** A nav-bar link that always stays neutral-colored — for actions like HELP that don't switch screens. */
    private JLabel actionLink(String text, Runnable action) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.uiBoldFont(13));
        label.setForeground(new Color(255, 255, 255, 190));
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                label.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                label.setForeground(new Color(255, 255, 255, 190));
            }
        });
        return label;
    }

    /** Highlights the given nav item as the active screen (LOGIN/SIGNUP map onto HOME). */
    public void setActive(String screen) {
        activeKey = ("LOGIN".equals(screen) || "SIGNUP".equals(screen)) ? "HOME" : screen;
        for (Map.Entry<String, JLabel> entry : links.entrySet()) {
            boolean isActive = entry.getKey().equals(activeKey);
            entry.getValue().setForeground(isActive ? Color.WHITE : new Color(255, 255, 255, 190));
        }
    }

    private JComponent minimizeButton(BoreApp app) {
        MinimizeMark mark = new MinimizeMark();
        mark.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        mark.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                app.minimizeWindow();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                mark.setHover(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mark.setHover(false);
            }
        });
        return mark;
    }

    private JComponent maximizeButton(BoreApp app) {
        MaximizeMark mark = new MaximizeMark();
        mark.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        mark.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                app.toggleMaximize();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                mark.setHover(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mark.setHover(false);
            }
        });
        return mark;
    }

    private JComponent closeButton(BoreApp app) {
        CloseMark close = new CloseMark();
        close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        close.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                app.dispose();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                close.setHover(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                close.setHover(false);
            }
        });
        return close;
    }

    /** Small custom-painted "_" — window minimize control. */
    private static class MinimizeMark extends JComponent {
        private boolean hover = false;

        MinimizeMark() {
            setPreferredSize(new Dimension(16, 16));
            setOpaque(false);
        }

        void setHover(boolean hover) {
            this.hover = hover;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new java.awt.BasicStroke(2f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            g2.setColor(hover ? UITheme.ACCENT_SOFT : new Color(255, 255, 255, 190));
            int y = getHeight() - 4;
            g2.drawLine(3, y, getWidth() - 3, y);
            g2.dispose();
        }
    }

    /** Small custom-painted square outline — window maximize/restore control. */
    private static class MaximizeMark extends JComponent {
        private boolean hover = false;

        MaximizeMark() {
            setPreferredSize(new Dimension(16, 16));
            setOpaque(false);
        }

        void setHover(boolean hover) {
            this.hover = hover;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new java.awt.BasicStroke(1.6f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            g2.setColor(hover ? UITheme.ACCENT_SOFT : new Color(255, 255, 255, 190));
            int pad = 3;
            g2.drawRect(pad, pad, getWidth() - pad * 2, getHeight() - pad * 2);
            g2.dispose();
        }
    }

    /** Small custom-painted "X" — avoids relying on a unicode glyph that may render as a missing-char box. */
    private static class CloseMark extends JComponent {
        private boolean hover = false;

        CloseMark() {
            setPreferredSize(new Dimension(16, 16));
            setOpaque(false);
        }

        void setHover(boolean hover) {
            this.hover = hover;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new java.awt.BasicStroke(2f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            g2.setColor(hover ? UITheme.ACCENT_SOFT : new Color(255, 255, 255, 190));
            int pad = 3;
            g2.drawLine(pad, pad, getWidth() - pad, getHeight() - pad);
            g2.drawLine(getWidth() - pad, pad, pad, getHeight() - pad);
            g2.dispose();
        }
    }

    /** Small custom-painted circular logo mark — avoids relying on an emoji glyph. */
    private static class LogoMark extends JComponent {
        LogoMark() {
            setPreferredSize(new Dimension(22, 22));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(UITheme.ACCENT_SOFT);
            g2.fillOval(0, 0, getWidth(), getHeight());
            g2.setColor(Color.WHITE);
            g2.setFont(UITheme.uiBoldFont(12));
            String letter = "B";
            java.awt.FontMetrics fm = g2.getFontMetrics();
            int tx = (getWidth() - fm.stringWidth(letter)) / 2;
            int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(letter, tx, ty);
            g2.dispose();
        }
    }

    private void enableDragging(BoreApp app) {
        MouseAdapter dragHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragOffset = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                Point current = e.getLocationOnScreen();
                app.setLocation(current.x - dragOffset.x, current.y - dragOffset.y);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    app.toggleMaximize();
                }
            }
        };
        addMouseListener(dragHandler);
        addMouseMotionListener(dragHandler);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        GradientPaint gp = new GradientPaint(
                0, 0, UITheme.NAV_GRADIENT_START,
                getWidth(), 0, UITheme.NAV_GRADIENT_END);
        g2.setPaint(gp);
        g2.fillRoundRect(8, 6, getWidth() - 16, getHeight() - 12, 44, 44);
        g2.dispose();
        super.paintComponent(g);
    }
}