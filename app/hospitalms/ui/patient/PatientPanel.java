package hospitalms.ui.patient;

import hospitalms.controller.PatientController;
import hospitalms.model.Patient;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PatientPanel extends JPanel {
    private final PatientController controller = new PatientController();
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Gender", "Age", "Phone", "Address"}, 0);
    private final JTable table = new JTable(tableModel);
    private List<Patient> patients = new ArrayList<>();

    public PatientPanel() {
        setLayout(new BorderLayout());
        buildUI();
        refreshTable();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        header.setBackground(Color.WHITE);

        JLabel title = new JLabel("Patient Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> createPatient());
        editButton.addActionListener(e -> editSelectedPatient());
        deleteButton.addActionListener(e -> deleteSelectedPatient());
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

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        patients = controller.getPatients();
        for (Patient patient : patients) {
            tableModel.addRow(new Object[]{
                    patient.getId(),
                    patient.getName(),
                    patient.getGender(),
                    patient.getAge(),
                    patient.getPhone(),
                    patient.getAddress()
            });
        }
    }

    public void openAddPatientDialog() {
        createPatient();
    }

    private void createPatient() {
        Patient patient = showPatientDialog(null);
        if (patient != null) {
            if (controller.createPatient(patient)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Patient added successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Unable to add patient.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editSelectedPatient() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a patient first.");
            return;
        }
        Patient existing = patients.get(selectedRow);
        Patient updated = showPatientDialog(existing);
        if (updated != null) {
            updated.setId(existing.getId());
            if (controller.modifyPatient(updated)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Patient updated successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Unable to update patient.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedPatient() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a patient first.");
            return;
        }
        Patient existing = patients.get(selectedRow);
        if (JOptionPane.showConfirmDialog(this, "Delete patient " + existing.getName() + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (controller.removePatient(existing.getId())) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Patient deleted.");
            } else {
                JOptionPane.showMessageDialog(this, "Unable to delete patient.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Patient showPatientDialog(Patient existing) {
        JTextField nameField = new JTextField();
        JComboBox<String> genderField = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        JTextField ageField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField addressField = new JTextField();

        if (existing != null) {
            nameField.setText(existing.getName());
            genderField.setSelectedItem(existing.getGender());
            ageField.setText(String.valueOf(existing.getAge()));
            phoneField.setText(existing.getPhone());
            addressField.setText(existing.getAddress());
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Name:")); panel.add(nameField);
        panel.add(new JLabel("Gender:")); panel.add(genderField);
        panel.add(new JLabel("Age:")); panel.add(ageField);
        panel.add(new JLabel("Phone:")); panel.add(phoneField);
        panel.add(new JLabel("Address:")); panel.add(addressField);

        int result = JOptionPane.showConfirmDialog(this, panel, existing == null ? "Add Patient" : "Edit Patient", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                int age = Integer.parseInt(ageField.getText().trim());
                return new Patient(nameField.getText().trim(), (String) genderField.getSelectedItem(), age, phoneField.getText().trim(), addressField.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid age.", "Validation error", JOptionPane.WARNING_MESSAGE);
            }
        }
        return null;
    }
}
