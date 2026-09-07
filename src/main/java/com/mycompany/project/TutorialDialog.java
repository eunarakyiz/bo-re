package com.mycompany.project;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Frame;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

/**
 * A short, skippable slideshow explaining the basics of the app — how to
 * sign up/log in, borrow an item, return an item, and what the dashboard is
 * for. Opens from the nav bar's HELP link at any time, and automatically
 * once right after a student finishes signing up.
 */
public class TutorialDialog extends JDialog {

    private static class Slide {
        final String title;
        final String body;

        Slide(String title, String body) {
            this.title = title;
            this.body = body;
        }
    }

    private final Slide[] slides = {
            new Slide(
                    "Welcome to BO-RE!",
                    "BO-RE is where you borrow and return school equipment. This quick tour covers the basics — it only takes a minute."
            ),
            new Slide(
                    "Signing Up & Logging In",
                    "New here? Hit CONTINUE on the home screen to create a student account. Already have one? Hit LOG IN instead. Forgot your password? There's a reset link right on the login screen."
            ),
            new Slide(
                    "Borrowing an Item",
                    "Click BORROW in the top bar. Pick your strand, choose an available item, fill in the quantity and expected return date, review, then confirm."
            ),
            new Slide(
                    "Returning an Item",
                    "Click RETURN in the top bar to jump straight to your Borrowed Items list, then hit RETURN next to anything you're bringing back."
            ),
            new Slide(
                    "Your Dashboard",
                    "From RETURN (once logged in) you can also check your Returned Items, your full activity Log, reset your password, and Log Out when you're done."
            )
    };

    private int index = 0;
    private final JLabel titleLabel = new JLabel();
    private final JLabel bodyLabel = new JLabel();
    private final JPanel dots = new JPanel();
    private final TextActionButton backBtn = new TextActionButton("Back", false);
    private final TextActionButton nextBtn = new TextActionButton("Next", true);

    public TutorialDialog(Frame owner) {
        super(owner, "Getting Started", true);
        setUndecorated(true);
        setSize(560, 360);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(30, 26, 34));
        root.setBorder(BorderFactory.createLineBorder(UITheme.ACCENT_SOFT, 1));
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildCenter(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        render();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 0, 14));

        JLabel brand = new JLabel("BO-RE TUTORIAL");
        brand.setFont(UITheme.uiBoldFont(12));
        brand.setForeground(UITheme.ACCENT_SOFT);
        header.add(brand, BorderLayout.WEST);

        TextActionButton skip = new TextActionButton("Skip", false);
        skip.addActionListener(e -> dispose());
        header.add(skip, BorderLayout.EAST);

        return header;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(BorderFactory.createEmptyBorder(28, 40, 10, 40));

        titleLabel.setFont(UITheme.serifTitleFont(24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(titleLabel);
        center.add(Box.createVerticalStrut(14));

        bodyLabel.setFont(UITheme.uiFont(14));
        bodyLabel.setForeground(UITheme.INK_DIM);
        bodyLabel.setHorizontalAlignment(SwingConstants.CENTER);
        bodyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(bodyLabel);

        return center;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 24, 20, 24));

        dots.setOpaque(false);
        footer.add(dots, BorderLayout.CENTER);

        backBtn.addActionListener(e -> {
            index--;
            render();
        });
        footer.add(backBtn, BorderLayout.WEST);

        nextBtn.addActionListener(e -> onNext());
        footer.add(nextBtn, BorderLayout.EAST);

        return footer;
    }

    private void onNext() {
        if (index >= slides.length - 1) {
            dispose();
        } else {
            index++;
            render();
        }
    }

    private void render() {
        Slide s = slides[index];
        titleLabel.setText(s.title);
        bodyLabel.setText("<html><body style='width:380px;text-align:center;'>" + s.body + "</body></html>");

        backBtn.setEnabled(index > 0);
        nextBtn.setText(index == slides.length - 1 ? "GET STARTED" : "NEXT");
        nextBtn.revalidate();

        dots.removeAll();
        for (int i = 0; i < slides.length; i++) {
            JLabel dot = new JLabel("\u25CF");
            dot.setForeground(i == index ? UITheme.ACCENT_SOFT : new Color(255, 255, 255, 60));
            dots.add(dot);
        }
        dots.revalidate();
        dots.repaint();
    }
}