package com.mycompany.project;

import javax.swing.*;
import java.awt.*;

/**
 * A modal "About" popup styled like a Terms & Conditions dialog:
 * a title, a scrollable block of text, and a Close button.
 *
 * This is a hand-written class (not a NetBeans Form), so it's fully
 * editable in Source view with no generated/protected block.
 *
 * Usage from any ABOUT button's action handler:
 *   new AboutDialog(this).setVisible(true);
 */
public class AboutDialog extends JDialog {

    public AboutDialog(Frame owner) {
        super(owner, "About BO-RE", true); // true = modal, like a T&C popup

        setSize(420, 420);
        setLocationRelativeTo(owner);
        setResizable(false);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.setBackground(new Color(255, 204, 255));

        JLabel title = new JLabel("School BO-RE System", SwingConstants.CENTER);
        title.setFont(new Font("Ravie", Font.BOLD, 20));
        title.setForeground(new Color(255, 153, 204));
        content.add(title, BorderLayout.NORTH);

        JTextArea aboutText = new JTextArea();
        aboutText.setEditable(false);
        aboutText.setLineWrap(true);
        aboutText.setWrapStyleWord(true);
        aboutText.setFont(new Font("SansSerif", Font.PLAIN, 13));
        aboutText.setMargin(new Insets(8, 8, 8, 8));
        // TODO: replace this placeholder with your real about/terms text.
        aboutText.setText(
                "By using this application, you agree to use it responsibly "
              + "and only for its intended purpose within the school.\n\n"
              + "Version 1.0\n"
              + "Developed as a school project.\n\n"
              + " A School Bo-Re System in a school is a system used to manage the lending and returning of school resources. The system records every borrowing and return transaction, including the borrower's information, the item borrowed, the borrowing date, the due date, and the return date. It also tracks item availability, monitors overdue or unreturned items, and maintains a complete borrowing history for accountability."
              +"\n\n The system maintains accurate records, sends reminders for overdue items, and generates reports on borrowing activities. By automating these processes, the system improves efficiency, enhances inventory management, and ensures that school resources are available for everyone who needs them. By providing a centralized platform for managing school resources, the system helps reduce lost or misplaced items, improves inventory control, and ensures that resources are distributed fairly and are readily available to all members of the school community. This makes the borrowing and return process faster, more accurate, transparent, and convenient for everyone in the school."
                +""
        );

        JScrollPane scrollPane = new JScrollPane(aboutText);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        content.add(scrollPane, BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(closeButton);
        content.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(content);
    }
}