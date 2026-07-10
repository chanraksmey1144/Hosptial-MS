package hospitalms.ui.doctor;

import hospitalms.controller.DoctorController;
import hospitalms.model.Doctor;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DoctorPanel extends JPanel {
    private final DoctorController controller = new DoctorController();
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Gender", "Specialization", "Phone"}, 0);
    private final JTable table = new JTable(tableModel);
    private List<Doctor> doctors = new ArrayList<>();

    public DoctorPanel() {
        setLayout(new BorderLayout());
        buildUI();
        refreshTable();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        header.setBackground(Color.WHITE);

        JLabel title = new JLabel("Doctor Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> createDoctor());
        editButton.addActionListener(e -> editSelectedDoctor());
        deleteButton.addActionListener(e -> deleteSelectedDoctor());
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
        doctors = controller.getDoctors();
        for (Doctor doctor : doctors) {
            tableModel.addRow(new Object[]{
                    doctor.getId(),
                    doctor.getName(),
                    doctor.getGender(),
                    doctor.getSpecialization(),
                    doctor.getPhone()
            });
        }
    }

    private void createDoctor() {
        Doctor doctor = showDoctorDialog(null);
        if (doctor != null) {
            if (controller.createDoctor(doctor)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Doctor added successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Unable to add doctor.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editSelectedDoctor() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a doctor first.");
            return;
        }
        Doctor existing = doctors.get(selectedRow);
        Doctor updated = showDoctorDialog(existing);
        if (updated != null) {
            updated.setId(existing.getId());
            if (controller.modifyDoctor(updated)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Doctor updated successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Unable to update doctor.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedDoctor() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a doctor first.");
            return;
        }
        Doctor existing = doctors.get(selectedRow);
        if (JOptionPane.showConfirmDialog(this, "Delete doctor " + existing.getName() + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (controller.removeDoctor(existing.getId())) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Doctor deleted.");
            } else {
                JOptionPane.showMessageDialog(this, "Unable to delete doctor.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Doctor showDoctorDialog(Doctor existing) {
        JTextField nameField = new JTextField();
        JComboBox<String> genderField = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        JTextField specializationField = new JTextField();
        JTextField phoneField = new JTextField();

        if (existing != null) {
            nameField.setText(existing.getName());
            genderField.setSelectedItem(existing.getGender());
            specializationField.setText(existing.getSpecialization());
            phoneField.setText(existing.getPhone());
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Name:")); panel.add(nameField);
        panel.add(new JLabel("Gender:")); panel.add(genderField);
        panel.add(new JLabel("Specialization:")); panel.add(specializationField);
        panel.add(new JLabel("Phone:")); panel.add(phoneField);

        int result = JOptionPane.showConfirmDialog(this, panel, existing == null ? "Add Doctor" : "Edit Doctor", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            return new Doctor(nameField.getText().trim(), (String) genderField.getSelectedItem(), specializationField.getText().trim(), phoneField.getText().trim());
        }
        return null;
    }
}
