package com.mycompany.project;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * The Borrow flow, redesigned as a step-by-step wizard: pick a strand, pick
 * an item, fill in the borrow details, review, confirm. Plugs into
 * {@link BorrowPanel} exactly like the old flat-grid version did — same
 * constructor contract ({@code new BorrowFlowPanel(ownerFrame)}) — so no
 * other file needs to change to use this.
 * <p>
 * Student ID and name are pre-filled and locked from {@link Session}, since
 * the borrower is whoever is actually logged in — unlike the original
 * design mock-up (a kiosk with no login), a student here can't type in
 * someone else's ID.
 */
public class BorrowFlowPanel extends JPanel {

    private static final String[] STRANDS = {"ICT", "EIM", "CAREGIVING", "HE"};

    private final JFrame owner;
    private final JPanel stageContent = new JPanel(new BorderLayout());

    // Wizard state — reset when returning to the strand picker.
    private String selectedStrand;
    private ItemHandler.Item selectedItem;
    private String quantityText = "1";
    private String expectedReturnText = "";

    public BorrowFlowPanel(JFrame owner) {
        this.owner = owner;
        setOpaque(false);
        setLayout(new GridBagLayout());

        GlassPanel stage = new GlassPanel(new BorderLayout());
        stage.setPreferredSize(new Dimension(920, 560));
        stage.setBorder(BorderFactory.createEmptyBorder(30, 42, 26, 42));

        stageContent.setOpaque(false);
        stage.add(stageContent, BorderLayout.CENTER);

        add(stage);

        showStrandScreen();
    }

    private void setScreen(JPanel screen) {
        stageContent.removeAll();
        stageContent.add(screen, BorderLayout.CENTER);
        stageContent.revalidate();
        stageContent.repaint();
    }

    // ---------- Screen 1: pick a strand ----------

    private void showStrandScreen() {
        selectedStrand = null;
        selectedItem = null;
        quantityText = "1";
        expectedReturnText = "";

        JPanel panel = new JPanel(new BorderLayout(0, 26));
        panel.setOpaque(false);
        panel.add(headline("Pick your TechPro"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, STRANDS.length, 22, 22));
        grid.setOpaque(false);
        for (String strand : STRANDS) {
            grid.add(buildStrandCard(strand));
        }
        panel.add(grid, BorderLayout.CENTER);

        setScreen(panel);
    }

    private JPanel buildStrandCard(String strand) {
        SelectableCard card = new SelectableCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        IconTile icon = new IconTile(IconTile.Kind.STRAND, strand, 96);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(icon);
        card.add(Box.createVerticalStrut(12));

        JLabel label = underlinedLabel("HE".equals(strand) ? "H.E." : strand, 20);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(label);

        card.onClick(() -> {
            selectedStrand = strand;
            selectedItem = null;
            showItemScreen();
        });

        return card;
    }

    // ---------- Screen 2: pick an item within the strand ----------

    private void showItemScreen() {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.add(headline("Available Items"), BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(crumb(("HE".equals(selectedStrand) ? "H.E." : selectedStrand) + " TECHPRO"));

        List<ItemHandler.Item> items = ItemHandler.getItemsByStrand(selectedStrand);

        if (items.isEmpty()) {
            JLabel empty = new JLabel("No items assigned to this strand yet.", SwingConstants.CENTER);
            empty.setFont(UITheme.uiFont(14));
            empty.setForeground(UITheme.INK_DIM);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            empty.setBorder(BorderFactory.createEmptyBorder(40, 10, 40, 10));
            center.add(empty);
        } else {
            int columns = Math.min(4, items.size());
            JPanel grid = new JPanel(new GridLayout(0, columns, 20, 20));
            grid.setOpaque(false);
            grid.setAlignmentX(Component.CENTER_ALIGNMENT);
            for (ItemHandler.Item item : items) {
                grid.add(buildItemCard(item));
            }
            center.add(grid);
        }

        panel.add(center, BorderLayout.CENTER);
        panel.add(buildActionBar(
                textBtn("CANCEL", false, this::showStrandScreen),
                textBtn("BORROW THIS", true, selectedItem != null ? this::showProfileScreen : null)
        ), BorderLayout.SOUTH);

        setScreen(panel);
    }

    private JPanel buildItemCard(ItemHandler.Item item) {
        SelectableCard card = new SelectableCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        boolean outOfStock = item.quantityAvailable <= 0;
        boolean isSelected = selectedItem != null && selectedItem.id == item.id;

        IconTile icon = new IconTile(IconTile.Kind.ITEM, item.name, 88);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(icon);
        card.add(Box.createVerticalStrut(10));

        JLabel label = underlinedLabel(item.name.toUpperCase(), 16);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(label);

        JLabel qty = new JLabel(outOfStock ? "OUT OF STOCK" : "(" + item.quantityAvailable + ")");
        qty.setFont(UITheme.uiFont(13));
        qty.setForeground(outOfStock ? new Color(231, 139, 139) : UITheme.INK_DIM);
        qty.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(qty);

        card.setSelectedState(isSelected);
        card.setDisabledState(outOfStock);

        if (!outOfStock) {
            card.onClick(() -> {
                selectedItem = item;
                quantityText = "1";
                showItemScreen();
            });
        }

        return card;
    }

    // ---------- Screen 3: borrower's profile / details form ----------

    private void showProfileScreen() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.add(headline("Borrower's Profile"), BorderLayout.NORTH);

        JPanel layout = new JPanel(new BorderLayout(28, 0));
        layout.setOpaque(false);
        layout.add(buildItemPreview(), BorderLayout.WEST);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);
        c.weightx = 1;

        JTextField idField = darkField(Session.getStudentId());
        idField.setEditable(false);
        c.gridy = 0;
        fields.add(fieldRow("STUDENT ID", idField), c);

        JTextField nameField = darkField(Session.getFullName());
        nameField.setEditable(false);
        c.gridy = 1;
        fields.add(fieldRow("STUDENT NAME", nameField), c);

        JTextField itemField = darkField(selectedItem.name);
        itemField.setEditable(false);
        c.gridy = 2;
        fields.add(fieldRow("ITEM TO BORROW", itemField), c);

        JTextField qtyField = darkField(quantityText);
        c.gridy = 3;
        fields.add(fieldRow("QUANTITY (max " + selectedItem.quantityAvailable + ")", qtyField), c);

        JTextField borrowedField = darkField(LocalDate.now().toString());
        borrowedField.setEditable(false);
        c.gridy = 4;
        fields.add(fieldRow("DATE BORROWED", borrowedField), c);

        JTextField returnField = darkField(expectedReturnText);
        returnField.setToolTipText("YYYY-MM-DD");
        c.gridy = 5;
        fields.add(fieldRow("EXPECTED RETURN (YYYY-MM-DD)", returnField), c);

        layout.add(fields, BorderLayout.CENTER);
        panel.add(layout, BorderLayout.CENTER);

        panel.add(buildActionBar(
                textBtn("CANCEL", false, this::showStrandScreen),
                textBtn("CONTINUE", true, () -> {
                    if (!validateProfile(qtyField.getText(), returnField.getText())) {
                        return;
                    }
                    quantityText = qtyField.getText().trim();
                    expectedReturnText = returnField.getText().trim();
                    showReviewScreen();
                })
        ), BorderLayout.SOUTH);

        setScreen(panel);
    }

    private boolean validateProfile(String qtyText, String returnText) {
        int qty;
        try {
            qty = Integer.parseInt(qtyText.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a whole number.",
                    "Invalid quantity", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (qty < 1 || qty > selectedItem.quantityAvailable) {
            JOptionPane.showMessageDialog(this,
                    "Quantity must be between 1 and " + selectedItem.quantityAvailable + ".",
                    "Invalid quantity", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (returnText == null || returnText.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an expected return date.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        LocalDate returnDate;
        try {
            returnDate = LocalDate.parse(returnText.trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Expected return date must be in YYYY-MM-DD format.",
                    "Invalid date", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (returnDate.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this, "Expected return date can't be in the past.",
                    "Invalid date", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return true;
    }

    // ---------- Screen 4: review before confirming ----------

    private void showReviewScreen() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.add(headline("Borrower's Profile"), BorderLayout.NORTH);

        JPanel layout = new JPanel(new BorderLayout(28, 0));
        layout.setOpaque(false);
        layout.add(buildItemPreview(), BorderLayout.WEST);

        JPanel receipt = new JPanel(new GridBagLayout());
        receipt.setOpaque(false);
        receipt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.ACCENT_SOFT, 1, true),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(4, 0, 4, 0);

        c.gridy = 0;
        receipt.add(receiptRow("STUDENT ID", Session.getStudentId()), c);
        c.gridy = 1;
        receipt.add(receiptRow("STUDENT NAME", Session.getFullName()), c);
        c.gridy = 2;
        receipt.add(receiptRow("ITEM TO BORROW", selectedItem.name), c);
        c.gridy = 3;
        receipt.add(receiptRow("QUANTITY", quantityText), c);
        c.gridy = 4;
        receipt.add(receiptRow("DATE BORROWED", LocalDate.now().toString()), c);
        c.gridy = 5;
        receipt.add(receiptRow("EXPECTED RETURN", expectedReturnText), c);

        JPanel receiptWrap = new JPanel(new BorderLayout());
        receiptWrap.setOpaque(false);
        receiptWrap.add(receipt, BorderLayout.NORTH);
        layout.add(receiptWrap, BorderLayout.CENTER);

        panel.add(layout, BorderLayout.CENTER);

        panel.add(buildActionBar(
                textBtn("CANCEL", false, this::showStrandScreen),
                textBtn("CONFIRM BORROW", true, this::onConfirmBorrow)
        ), BorderLayout.SOUTH);

        setScreen(panel);
    }

    private void onConfirmBorrow() {
        int quantity = Integer.parseInt(quantityText.trim());

        ItemHandler.BorrowResult result = ItemHandler.borrowItem(
                Session.getUserId(),
                selectedItem.id,
                quantity,
                LocalDate.now().toString(),
                expectedReturnText.trim()
        );

        if (!result.success) {
            JOptionPane.showMessageDialog(this, result.message, "Borrow failed", JOptionPane.ERROR_MESSAGE);
            // Stock may have changed since the item grid was last loaded — go back to it.
            showItemScreen();
            return;
        }

        showDoneScreen();
    }

    // ---------- Screen 5: done ----------

    private void showDoneScreen() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        CheckBadge badge = new CheckBadge(64);
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(badge);
        content.add(Box.createVerticalStrut(14));

        JLabel title = new JLabel("Item borrowed successfully");
        title.setFont(UITheme.serifTitleFont(24));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(title);
        content.add(Box.createVerticalStrut(6));

        JLabel detail = new JLabel(
                "<html><body style='color:#ffffff;width:360px;text-align:center;'>"
                        + DashboardUI.escape(Session.getFullName()) + ", your "
                        + DashboardUI.escape(selectedItem.name.toLowerCase())
                        + " is reserved. Return it by " + expectedReturnText + ".</body></html>");
        detail.setFont(UITheme.uiFont(14));
        detail.setAlignmentX(Component.CENTER_ALIGNMENT);
        detail.setHorizontalAlignment(SwingConstants.CENTER);
        content.add(detail);
        content.add(Box.createVerticalStrut(20));

        TextActionButton home = textBtn("BACK TO HOME", true, this::showStrandScreen);
        home.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(home);

        panel.add(content);
        setScreen(panel);
    }

    // ---------- Shared building blocks ----------

    private JPanel buildItemPreview() {
        JPanel preview = new JPanel();
        preview.setOpaque(false);
        preview.setLayout(new BoxLayout(preview, BoxLayout.Y_AXIS));
        preview.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        IconTile icon = new IconTile(IconTile.Kind.ITEM, selectedItem.name, 108);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        preview.add(icon);
        preview.add(Box.createVerticalStrut(10));

        JLabel label = underlinedLabel(selectedItem.name.toUpperCase(), 16);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        preview.add(label);

        return preview;
    }

    private JPanel fieldRow(String labelText, JTextField field) {
        JPanel row = new JPanel(new BorderLayout(14, 0));
        row.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(UITheme.uiBoldFont(13));
        label.setForeground(Color.WHITE);
        label.setPreferredSize(new Dimension(190, label.getPreferredSize().height));
        row.add(label, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);

        return row;
    }

    private JPanel receiptRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);

        JLabel l = new JLabel(label);
        l.setFont(UITheme.uiFont(13));
        l.setForeground(UITheme.INK_DIM);
        row.add(l, BorderLayout.WEST);

        JLabel v = new JLabel(value == null ? "-" : value);
        v.setFont(UITheme.uiBoldFont(13));
        v.setForeground(Color.WHITE);
        v.setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(v, BorderLayout.EAST);

        return row;
    }

    private JPanel buildActionBar(TextActionButton left, TextActionButton right) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.DARK_FIELD_BORDER),
                BorderFactory.createEmptyBorder(16, 0, 0, 0)));
        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private TextActionButton textBtn(String text, boolean primary, Runnable action) {
        TextActionButton btn = new TextActionButton(text, primary);
        if (action != null) {
            btn.addActionListener(e -> action.run());
        } else {
            btn.setEnabled(false);
        }
        return btn;
    }

    private JLabel headline(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(UITheme.serifTitleFont(30));
        l.setForeground(Color.WHITE);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        return l;
    }

    private JLabel crumb(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(UITheme.uiFont(12));
        l.setForeground(UITheme.INK_DIM);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        return l;
    }

    private JLabel underlinedLabel(String text, int size) {
        JLabel l = new JLabel("<html><body style='color:#ffffff;'><u>"
                + DashboardUI.escape(text) + "</u></body></html>");
        l.setFont(UITheme.serifTitleFont(size));
        return l;
    }

    private JTextField darkField(String initialValue) {
        JTextField field = new JTextField(initialValue == null ? "" : initialValue);
        field.setFont(UITheme.uiFont(14));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBackground(UITheme.DARK_FIELD_BG);
        field.setOpaque(true);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.DARK_FIELD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return field;
    }
}