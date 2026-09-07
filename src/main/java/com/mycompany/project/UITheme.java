package com.mycompany.project;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Shared colors, fonts and widget builders for the single-window "BO-RE" app.
 * Nothing here depends on the NetBeans Form Editor — plain Java, so you can
 * tweak the palette in one place and have it apply to every screen.
 */
public final class UITheme {

    private UITheme() {
    }

    // ---------- Palette (visual-novel style: pink/lavender nav, dark glass buttons) ----------
    public static final Color NAV_GRADIENT_START = new Color(255, 214, 235, 235);
    public static final Color NAV_GRADIENT_END   = new Color(214, 190, 255, 235);
    public static final Color ACCENT_SOFT        = new Color(255, 153, 204);

    public static final Color BUBBLE_FILL   = new Color(255, 133, 190);
    public static final Color BUBBLE_SHADOW = new Color(0, 0, 0, 70);

    public static final Color PILL_BG       = new Color(28, 24, 28, 175);
    public static final Color PILL_BG_HOVER = new Color(48, 42, 48, 200);

    public static final Color CARD_BG     = new Color(20, 18, 22, 150);
    public static final Color WINDOW_BORDER = new Color(15, 12, 14);
    public static final Color COMBO_BG    = Color.WHITE;
    public static final Color INK_DIM     = new Color(255, 255, 255, 184);
    public static final Color TILE_BG     = new Color(230, 222, 235, 36);
    public static final Color TILE_BORDER = new Color(255, 255, 255, 26);
    public static final Color DARK_FIELD_BG     = new Color(0, 0, 0, 82);
    public static final Color DARK_FIELD_BORDER = new Color(255, 255, 255, 40);

    // Legacy palette kept for backward compatibility with older screens/dialogs.
    public static final Color NAV_BG          = NAV_GRADIENT_START;
    public static final Color TEXT_DARK       = new Color(80, 40, 65);
    public static final Color BUTTON_BG       = new Color(255, 133, 190);
    public static final Color BUTTON_BG_HOVER = new Color(255, 105, 170);
    public static final Color FIELD_BORDER    = new Color(230, 180, 210);
    public static final Color BG_MAIN         = new Color(255, 246, 251);

    // ---------- Fonts (fall back gracefully if a font isn't installed) ----------
    public static Font logoFont(int size) {
        return pick("Ravie", Font.BOLD, size);
    }

    public static Font scriptFont(int size) {
        return pick("Segoe Script", Font.BOLD | Font.ITALIC, size);
    }

    public static Font titleFont(int size) {
        return pick("Arial Black", Font.PLAIN, size);
    }

    /** Elegant serif headline/label font used by the Borrow wizard, matching the mock-up. */
    public static Font serifTitleFont(int size) {
        return pickAny(new String[]{"Cormorant Garamond", "Garamond", "Georgia", "Times New Roman"},
                Font.BOLD, size);
    }

    public static Font uiFont(int size) {
        return pick("Segoe UI", Font.PLAIN, size);
    }

    public static Font uiBoldFont(int size) {
        return pick("Segoe UI", Font.BOLD, size);
    }

    public static Font pick(String family, int style, int size) {
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String f : available) {
            if (f.equalsIgnoreCase(family)) {
                return new Font(family, style, size);
            }
        }
        return new Font(Font.SANS_SERIF, style == Font.PLAIN ? Font.BOLD : style, size);
    }

    /** Tries each family in order, falling back to a plain serif if none are installed. */
    public static Font pickAny(String[] families, int style, int size) {
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String want : families) {
            for (String have : available) {
                if (have.equalsIgnoreCase(want)) {
                    return new Font(want, style, size);
                }
            }
        }
        return new Font(Font.SERIF, style, size);
    }

    // ---------- Legacy nav bar (kept in case anything still references it) ----------
    public static JPanel createNavBar(ActionListener onReturn,
                                       ActionListener onBorrow,
                                       ActionListener onAbout,
                                       ActionListener onHome) {

        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(NAV_GRADIENT_START);
        nav.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel logo = new JLabel("BO - RE");
        logo.setFont(logoFont(16));
        logo.setForeground(ACCENT_SOFT);
        nav.add(logo, BorderLayout.WEST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttons.setOpaque(false);
        buttons.add(navButton("HOME", onHome));
        buttons.add(navButton("ABOUT", onAbout));
        buttons.add(navButton("BORROW", onBorrow));
        buttons.add(navButton("RETURN", onReturn));
        nav.add(buttons, BorderLayout.EAST);

        return nav;
    }

    private static JButton navButton(String text, ActionListener listener) {
        JButton b = flatButton(text);
        if (listener != null) {
            b.addActionListener(listener);
        }
        return b;
    }

    public static JButton flatButton(String text) {
        JButton b = new JButton(text);
        b.setFont(uiBoldFont(12));
        b.setForeground(Color.WHITE);
        b.setBackground(BUTTON_BG);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(BUTTON_BG_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(BUTTON_BG);
            }
        });
        return b;
    }

    // ---------- Form field builders (used by Login/Signup cards) ----------
    public static JTextField styledTextField(int columns) {
        JTextField f = new JTextField(columns);
        f.setFont(uiFont(14));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return f;
    }

    public static JPasswordField styledPasswordField(int columns) {
        JPasswordField f = new JPasswordField(columns);
        f.setFont(uiFont(14));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return f;
    }

    public static JComboBox<String> styledComboBox(String[] items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setFont(uiFont(14));
        box.setUI(new DarkComboBoxUI());
        box.setBackground(COMBO_BG);
        box.setForeground(TEXT_DARK);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 6)));
        box.setFocusable(false);
        return box;
    }

    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(uiBoldFont(13));
        l.setForeground(TEXT_DARK);
        return l;
    }
}