package hospitalms.ui.billing;

import hospitalms.controller.BillingController;
import hospitalms.controller.DoctorController;
import hospitalms.controller.PatientController;
import hospitalms.model.Billing;
import hospitalms.model.Doctor;
import hospitalms.model.Patient;
import hospitalms.ui.components.LookupItem;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class BillingPanel extends JPanel {
    private final BillingController controller = new BillingController();
    private final PatientController patientController = new PatientController();
    private final DoctorController doctorController = new DoctorController();
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"ID", "Patient", "Doctor", "Service", "Amount", "Date", "Status"}, 0);
    private final JTable table = new JTable(tableModel);
    private List<Billing> billings = new ArrayList<>();

    public BillingPanel() {
        setLayout(new BorderLayout());
        buildUI();
        refreshTable();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        header.setBackground(Color.WHITE);

        JLabel title = new JLabel("Billing Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> createBilling());
        editButton.addActionListener(e -> editSelectedBilling());
        deleteButton.addActionListener(e -> deleteSelectedBilling());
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
        table.setAutoCreateRowSorter(true);

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        billings = controller.getBillings();
        for (Billing billing : billings) {
            tableModel.addRow(new Object[]{
                    billing.getId(),
                    displayName(billing.getPatientName(), billing.getPatientId()),
                    displayName(billing.getDoctorName(), billing.getDoctorId()),
                    billing.getService(),
                    billing.getAmount(),
                    billing.getDate(),
                    billing.getStatus()
            });
        }
    }

    public void openCreateBillingDialog() {
        createBilling();
    }

    private void createBilling() {
        Billing billing = showBillingDialog(null);
        if (billing != null) {
            try {
                if (controller.createBill(billing)) {
                    refreshTable();
                    JOptionPane.showMessageDialog(this, "Billing record created.");
                } else {
                    showError("Unable to create billing.");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void editSelectedBilling() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a billing record first.");
            return;
        }
        Billing existing = billings.get(table.convertRowIndexToModel(selectedRow));
        Billing updated = showBillingDialog(existing);
        if (updated != null) {
            updated = new Billing(existing.getId(), updated.getPatientId(), updated.getDoctorId(), updated.getService(), updated.getAmount(), updated.getDate(), updated.getStatus());
            try {
                if (controller.updateBill(updated)) {
                    refreshTable();
                    JOptionPane.showMessageDialog(this, "Billing record updated.");
                } else {
                    showError("Unable to update billing.");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void deleteSelectedBilling() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a billing record first.");
            return;
        }
        Billing existing = billings.get(table.convertRowIndexToModel(selectedRow));
        if (JOptionPane.showConfirmDialog(this, "Delete billing for " + displayName(existing.getPatientName(), existing.getPatientId()) + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (controller.deleteBill(existing.getId())) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Billing record deleted.");
            } else {
                showError("Unable to delete billing.");
            }
        }
    }

    private Billing showBillingDialog(Billing existing) {
        JComboBox<LookupItem> patientField = new JComboBox<>();
        for (Patient patient : patientController.getPatients()) {
            patientField.addItem(new LookupItem(patient.getId(), patient.getName()));
        }
        JComboBox<LookupItem> doctorField = new JComboBox<>();
        for (Doctor doctor : doctorController.getDoctors()) {
            doctorField.addItem(new LookupItem(doctor.getId(), doctor.getName() + " - " + doctor.getSpecialization()));
        }
        JTextField serviceField = new JTextField();
        JTextField amountField = new JTextField();
        JTextField dateField = new JTextField(LocalDate.now().toString());
        JComboBox<String> statusField = new JComboBox<>(new String[]{"Unpaid", "Partially Paid", "Paid", "Cancelled"});

        if (existing != null) {
            selectItem(patientField, existing.getPatientId());
            selectItem(doctorField, existing.getDoctorId());
            serviceField.setText(existing.getService());
            amountField.setText(String.valueOf(existing.getAmount()));
            dateField.setText(existing.getDate());
            statusField.setSelectedItem(existing.getStatus());
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Patient:")); panel.add(patientField);
        panel.add(new JLabel("Doctor:")); panel.add(doctorField);
        panel.add(new JLabel("Service:")); panel.add(serviceField);
        panel.add(new JLabel("Amount:")); panel.add(amountField);
        panel.add(new JLabel("Date:")); panel.add(dateField);
        panel.add(new JLabel("Status:")); panel.add(statusField);

        int result = JOptionPane.showConfirmDialog(this, panel, existing == null ? "Add Billing" : "Edit Billing", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                LookupItem patient = (LookupItem) patientField.getSelectedItem();
                LookupItem doctor = (LookupItem) doctorField.getSelectedItem();
                if (patient == null || doctor == null) {
                    showError("Create at least one patient and one doctor before creating billing.");
                    return null;
                }
                double amount = Double.parseDouble(amountField.getText().trim());
                return new Billing(patient.getId(), doctor.getId(), serviceField.getText().trim(), amount, dateField.getText().trim(), (String) statusField.getSelectedItem());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Amount must be a valid number.", "Validation error", JOptionPane.WARNING_MESSAGE);
            }
        }
        return null;
    }

    private void selectItem(JComboBox<LookupItem> comboBox, int id) {
        for (int index = 0; index < comboBox.getItemCount(); index++) {
            if (comboBox.getItemAt(index).getId() == id) {
                comboBox.setSelectedIndex(index);
                return;
            }
        }
    }

    private String displayName(String name, int id) {
        return name == null || name.isBlank() ? "#" + id : name + " #" + id;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
