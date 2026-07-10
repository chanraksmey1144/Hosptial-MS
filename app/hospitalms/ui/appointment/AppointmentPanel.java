package hospitalms.ui.appointment;

import hospitalms.controller.AppointmentController;
import hospitalms.controller.DoctorController;
import hospitalms.controller.PatientController;
import hospitalms.model.Appointment;
import hospitalms.model.Doctor;
import hospitalms.model.Patient;
import hospitalms.ui.components.LookupItem;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AppointmentPanel extends JPanel {
    private final AppointmentController controller = new AppointmentController();
    private final PatientController patientController = new PatientController();
    private final DoctorController doctorController = new DoctorController();
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"ID", "Patient", "Doctor", "Date", "Time", "Status"}, 0);
    private final JTable table = new JTable(tableModel);
    private List<Appointment> appointments = new ArrayList<>();

    public AppointmentPanel() {
        setLayout(new BorderLayout());
        buildUI();
        refreshTable();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        header.setBackground(Color.WHITE);

        JLabel title = new JLabel("Appointment Scheduler");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> createAppointment());
        editButton.addActionListener(e -> editSelectedAppointment());
        deleteButton.addActionListener(e -> deleteSelectedAppointment());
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
        appointments = controller.getAppointments();
        for (Appointment appointment : appointments) {
            tableModel.addRow(new Object[]{
                    appointment.getId(),
                    displayName(appointment.getPatientName(), appointment.getPatientId()),
                    displayName(appointment.getDoctorName(), appointment.getDoctorId()),
                    appointment.getDate(),
                    appointment.getTime(),
                    appointment.getStatus()
            });
        }
    }

    public void openScheduleDialog() {
        createAppointment();
    }

    private void createAppointment() {
        Appointment appointment = showAppointmentDialog(null);
        if (appointment != null) {
            try {
                if (controller.schedule(appointment)) {
                    refreshTable();
                    JOptionPane.showMessageDialog(this, "Appointment created.");
                } else {
                    showError("Unable to create appointment.");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void editSelectedAppointment() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select an appointment first.");
            return;
        }
        Appointment existing = appointments.get(table.convertRowIndexToModel(selectedRow));
        Appointment updated = showAppointmentDialog(existing);
        if (updated != null) {
            updated.setId(existing.getId());
            try {
                if (controller.update(updated)) {
                    refreshTable();
                    JOptionPane.showMessageDialog(this, "Appointment updated.");
                } else {
                    showError("Unable to update appointment.");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void deleteSelectedAppointment() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select an appointment first.");
            return;
        }
        Appointment existing = appointments.get(table.convertRowIndexToModel(selectedRow));
        if (JOptionPane.showConfirmDialog(this, "Cancel appointment for " + displayName(existing.getPatientName(), existing.getPatientId()) + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (controller.cancel(existing.getId())) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Appointment cancelled.");
            } else {
                showError("Unable to cancel appointment.");
            }
        }
    }

    private Appointment showAppointmentDialog(Appointment existing) {
        JComboBox<LookupItem> patientField = new JComboBox<>();
        for (Patient patient : patientController.getPatients()) {
            patientField.addItem(new LookupItem(patient.getId(), patient.getName()));
        }
        JComboBox<LookupItem> doctorField = new JComboBox<>();
        for (Doctor doctor : doctorController.getDoctors()) {
            doctorField.addItem(new LookupItem(doctor.getId(), doctor.getName() + " - " + doctor.getSpecialization()));
        }
        JTextField dateField = new JTextField(LocalDate.now().toString());
        JTextField timeField = new JTextField("09:00");
        JComboBox<String> statusField = new JComboBox<>(new String[]{"Scheduled", "Confirmed", "Completed", "Cancelled"});

        if (existing != null) {
            selectItem(patientField, existing.getPatientId());
            selectItem(doctorField, existing.getDoctorId());
            dateField.setText(existing.getDate());
            timeField.setText(existing.getTime());
            statusField.setSelectedItem(existing.getStatus());
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Patient:")); panel.add(patientField);
        panel.add(new JLabel("Doctor:")); panel.add(doctorField);
        panel.add(new JLabel("Date:")); panel.add(dateField);
        panel.add(new JLabel("Time:")); panel.add(timeField);
        panel.add(new JLabel("Status:")); panel.add(statusField);

        int result = JOptionPane.showConfirmDialog(this, panel, existing == null ? "Add Appointment" : "Edit Appointment", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            LookupItem patient = (LookupItem) patientField.getSelectedItem();
            LookupItem doctor = (LookupItem) doctorField.getSelectedItem();
            if (patient == null || doctor == null) {
                showError("Create at least one patient and one doctor before scheduling.");
                return null;
            }
            return new Appointment(patient.getId(), doctor.getId(), dateField.getText().trim(), timeField.getText().trim(), (String) statusField.getSelectedItem());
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
