package com.mycompany.project;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Landing card shown first: the big bubble "BO-RE" logo, a LOG IN button, a
 * CONTINUE button (goes to Sign Up), and a footer link, matching the mock-up
 * layout.
 */
public class HomePanel extends JPanel {

    public HomePanel(BoreApp app) {
        setOpaque(false);
        setLayout(new BorderLayout());

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 34, 0);
        center.add(new BubbleTitleLabel("BO-RE", 92), gbc);

        PillButton loginBtn = new PillButton("LOG IN");
        loginBtn.addActionListener(e -> app.showLogin());
        gbc.gridy = 1;
        gbc.insets = new Insets(8, 0, 8, 0);
        center.add(loginBtn, gbc);

        PillButton continueBtn = new PillButton("SIGN UP");
        continueBtn.addActionListener(e -> app.showSignup());
        gbc.gridy = 2;
        center.add(continueBtn, gbc);

        add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        PillButton siteBtn = new PillButton("WWW.BORE.EDU.PH");
        siteBtn.addActionListener(e -> app.showAbout());
        footer.add(siteBtn);
        add(footer, BorderLayout.SOUTH);
    }
}