package hospitalms.ui.pharmacy;

import hospitalms.controller.MedicineController;
import hospitalms.domain.Medicine;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PharmacyPanel extends JPanel {
    private final MedicineController controller = new MedicineController();
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Category", "Stock", "Price"}, 0);
    private final JTable table = new JTable(tableModel);
    private List<Medicine> medicines = new ArrayList<>();

    public PharmacyPanel() {
        setLayout(new BorderLayout());
        buildUI();
        refreshTable();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        header.setBackground(Color.WHITE);

        JLabel title = new JLabel("Pharmacy Inventory");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> createMedicine());
        editButton.addActionListener(e -> editSelectedMedicine());
        deleteButton.addActionListener(e -> deleteSelectedMedicine());
        refreshButton.addActionListener(e -> refreshTable());

        actions.add(addButton);
        actions.add(editButton);
        actions.add(deleteButton);
        actions.add(refreshButton);
        header.add(actions, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        table.setFillsViewportHeight(true);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        medicines = controller.getMedicines();
        for (Medicine medicine : medicines) {
            tableModel.addRow(new Object[]{
                    medicine.getId(),
                    medicine.getName(),
                    medicine.getCategory(),
                    medicine.getStock(),
                    medicine.getPrice()
            });
        }
    }

    private void createMedicine() {
        Medicine medicine = showMedicineDialog(null);
        if (medicine != null) {
            if (controller.createMedicine(medicine)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Medicine added successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Unable to add medicine.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editSelectedMedicine() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a medicine first.");
            return;
        }
        Medicine existing = medicines.get(selectedRow);
        Medicine updated = showMedicineDialog(existing);
        if (updated != null) {
            updated.setId(existing.getId());
            if (controller.updateMedicine(updated)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Medicine updated successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Unable to update medicine.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedMedicine() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a medicine first.");
            return;
        }
        Medicine existing = medicines.get(selectedRow);
        if (JOptionPane.showConfirmDialog(this, "Delete medicine " + existing.getName() + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (controller.deleteMedicine(existing.getId())) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Medicine deleted.");
            } else {
                JOptionPane.showMessageDialog(this, "Unable to delete medicine.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Medicine showMedicineDialog(Medicine existing) {
        JTextField nameField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField stockField = new JTextField();
        JTextField priceField = new JTextField();

        if (existing != null) {
            nameField.setText(existing.getName());
            categoryField.setText(existing.getCategory());
            stockField.setText(String.valueOf(existing.getStock()));
            priceField.setText(String.valueOf(existing.getPrice()));
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Name:")); panel.add(nameField);
        panel.add(new JLabel("Category:")); panel.add(categoryField);
        panel.add(new JLabel("Stock:")); panel.add(stockField);
        panel.add(new JLabel("Price: $")); panel.add(priceField);

        int result = JOptionPane.showConfirmDialog(this, panel, existing == null ? "Add Medicine" : "Edit Medicine", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                int stock = Integer.parseInt(stockField.getText().trim());
                double price = Double.parseDouble(priceField.getText().trim());
                return new Medicine(nameField.getText().trim(), categoryField.getText().trim(), stock, price);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid stock and price.", "Validation error", JOptionPane.WARNING_MESSAGE);
            }
        }
        return null;
    }
}
