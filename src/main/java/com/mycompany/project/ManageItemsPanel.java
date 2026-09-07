package com.mycompany.project;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Admin screen: add new inventory items, edit an item's stock quantity,
 * name, or strand, or delete it entirely. The strand assigned here is what
 * the Borrow wizard's strand-scoped item grid reads — an item with no
 * strand won't show up there.
 */
public class ManageItemsPanel extends JPanel {

    private static final String[] STRANDS = {"ICT", "EIM", "HE", "CAREGIVING"};

    private final JPanel list = new JPanel();
    private JTextField newNameField;
    private JTextField newQuantityField;
    private JComboBox<String> newStrandField;
    private PillButton addBtn;

    public ManageItemsPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        add(buildAddForm(), BorderLayout.NORTH);

        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        add(list, BorderLayout.CENTER);
    }

    private JPanel buildAddForm() {
        GlassPanel form = new GlassPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        form.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        newNameField = UITheme.styledTextField(12);
        newQuantityField = UITheme.styledTextField(4);
        newStrandField = UITheme.styledComboBox(STRANDS);

        form.add(labeled("ITEM NAME:", newNameField));
        form.add(labeled("QTY:", newQuantityField));
        form.add(labeled("STRAND:", newStrandField));

        addBtn = new PillButton("ADD ITEM", false);
        addBtn.addActionListener(e -> onAdd());
        form.add(addBtn);

        return form;
    }

    /** Used by AdminDashboardPanel to make this the window's default (Enter-triggers) button while this tab is active. */
    public PillButton getAddButton() {
        return addBtn;
    }

    private JPanel labeled(String text, java.awt.Component field) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        p.add(DashboardUI.emptyLabel(text));
        p.add(field);
        return p;
    }

    public void refresh() {
        list.removeAll();

        List<ItemHandler.Item> items = ItemHandler.getAllItems();

        if (items.isEmpty()) {
            list.add(DashboardUI.emptyLabel("No items in the inventory yet."));
        } else {
            for (ItemHandler.Item item : items) {
                list.add(buildRow(item));
                list.add(Box.createVerticalStrut(8));
            }
        }

        list.revalidate();
        list.repaint();
    }

    private JPanel buildRow(ItemHandler.Item item) {
        GlassPanel row = DashboardUI.row(new BorderLayout(12, 0));

        String strandLabel = item.strand != null ? item.strand : "No strand assigned";

        row.add(DashboardUI.htmlLabel(
                "<b>" + DashboardUI.escape(item.name) + "</b>"
                        + "<br><span style='color:#cccccc;'>Available: " + item.quantityAvailable
                        + " &nbsp;|&nbsp; Strand: " + DashboardUI.escape(strandLabel) + "</span>"
        ), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        JTextField qtyField = UITheme.styledTextField(3);
        qtyField.setText(String.valueOf(item.quantityAvailable));
        actions.add(qtyField);

        JComboBox<String> strandField = UITheme.styledComboBox(STRANDS);
        if (item.strand != null) {
            strandField.setSelectedItem(item.strand);
        }
        actions.add(strandField);

        PillButton saveBtn = new PillButton("SAVE", false);
        saveBtn.addActionListener(e -> onSaveRow(item, qtyField, strandField));
        actions.add(saveBtn);

        PillButton renameBtn = new PillButton("RENAME", false);
        renameBtn.addActionListener(e -> onRename(item));
        actions.add(renameBtn);

        PillButton deleteBtn = new PillButton("DELETE", false);
        deleteBtn.addActionListener(e -> onDelete(item));
        actions.add(deleteBtn);

        row.add(actions, BorderLayout.EAST);

        return row;
    }

    private void onAdd() {
        String name = newNameField.getText().trim();
        String quantityText = newQuantityField.getText().trim();
        String strand = (String) newStrandField.getSelectedItem();

        if (name.isEmpty() || quantityText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both a name and a quantity.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a whole number.",
                    "Invalid quantity", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ItemHandler.BorrowResult result = ItemHandler.addItem(name, quantity, strand);

        JOptionPane.showMessageDialog(this, result.message,
                result.success ? "Success" : "Failed",
                result.success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

        if (result.success) {
            newNameField.setText("");
            newQuantityField.setText("");
            refresh();
        }
    }

    private void onSaveRow(ItemHandler.Item item, JTextField qtyField, JComboBox<String> strandField) {
        int quantity;
        try {
            quantity = Integer.parseInt(qtyField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a whole number.",
                    "Invalid quantity", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String strand = (String) strandField.getSelectedItem();

        ItemHandler.BorrowResult result = ItemHandler.updateItem(item.id, item.name, quantity, strand);

        if (!result.success) {
            JOptionPane.showMessageDialog(this, result.message, "Failed", JOptionPane.ERROR_MESSAGE);
        }

        refresh();
    }

    private void onRename(ItemHandler.Item item) {
        String newName = JOptionPane.showInputDialog(this, "New name for \"" + item.name + "\":", item.name);

        if (newName == null || newName.trim().isEmpty()) {
            return;
        }

        ItemHandler.BorrowResult result =
                ItemHandler.updateItem(item.id, newName.trim(), item.quantityAvailable, item.strand);

        if (!result.success) {
            JOptionPane.showMessageDialog(this, result.message, "Failed", JOptionPane.ERROR_MESSAGE);
        }

        refresh();
    }

    private void onDelete(ItemHandler.Item item) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete \"" + item.name + "\"? This cannot be undone.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        ItemHandler.BorrowResult result = ItemHandler.deleteItem(item.id);

        JOptionPane.showMessageDialog(this, result.message,
                result.success ? "Success" : "Failed",
                result.success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

        if (result.success) {
            refresh();
        }
    }
}