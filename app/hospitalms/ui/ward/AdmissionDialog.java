package hospitalms.ui.ward;

import hospitalms.domain.Admission;
import hospitalms.domain.Ward;
import hospitalms.model.Patient;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class AdmissionDialog {
    private AdmissionDialog() {
    }

    public static Admission showAdmissionDialog(JFrame parent, Admission existing,
            List<Patient> patients, List<Ward> wards) {
        if (patients == null || patients.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Create a patient before admitting.", "No patients",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (wards == null || wards.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Create a ward before admitting.", "No wards",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }

        JComboBox<LookupItem> patientField = new JComboBox<>();
        for (Patient patient : patients) {
            patientField.addItem(new LookupItem(patient.getId(), patient.getName()));
        }

        JComboBox<LookupItem> wardField = new JComboBox<>();
        for (Ward ward : wards) {
            wardField.addItem(new LookupItem(ward.getId(),
                    ward.getName() + " (" + ward.getType() + ", " + ward.getCapacity() + " beds)"));
        }

        JTextField bedField = new JTextField();
        JTextField admissionDateField = new JTextField(LocalDate.now().toString());
        JTextField dischargeDateField = new JTextField();
        JTextArea diagnosisField = new JTextArea(3, 20);
        JComboBox<String> statusField = new JComboBox<>(new String[]{"Admitted", "Discharged", "Transferred"});

        if (existing != null) {
            selectItem(patientField, existing.getPatientId());
            selectItem(wardField, existing.getWardId());
            bedField.setText(String.valueOf(existing.getBedNumber()));
            admissionDateField.setText(existing.getAdmissionDate());
            dischargeDateField.setText(existing.getDischargeDate() == null ? "" : existing.getDischargeDate());
            diagnosisField.setText(existing.getDiagnosis() == null ? "" : existing.getDiagnosis());
            statusField.setSelectedItem(existing.getStatus());
        }

        JPanel fields = new JPanel(new GridLayout(0, 2, 8, 8));
        fields.add(new JLabel("Patient:"));
        fields.add(patientField);
        fields.add(new JLabel("Ward:"));
        fields.add(wardField);
        fields.add(new JLabel("Bed Number:"));
        fields.add(bedField);
        fields.add(new JLabel("Admission Date:"));
        fields.add(admissionDateField);
        fields.add(new JLabel("Discharge Date:"));
        fields.add(dischargeDateField);
        fields.add(new JLabel("Status:"));
        fields.add(statusField);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(fields, BorderLayout.NORTH);
        JPanel diagnosisPanel = new JPanel(new BorderLayout(0, 4));
        diagnosisPanel.add(new JLabel("Diagnosis / Notes:"), BorderLayout.NORTH);
        diagnosisPanel.add(new JScrollPane(diagnosisField), BorderLayout.CENTER);
        panel.add(diagnosisPanel, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(parent, panel,
                existing == null ? "Admit Patient" : "Edit Admission",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                LookupItem patient = (LookupItem) patientField.getSelectedItem();
                LookupItem ward = (LookupItem) wardField.getSelectedItem();
                int bedNumber = Integer.parseInt(bedField.getText().trim());
                return new Admission(
                        patient.id,
                        ward.id,
                        bedNumber,
                        admissionDateField.getText().trim(),
                        dischargeDateField.getText().trim(),
                        diagnosisField.getText().trim(),
                        (String) statusField.getSelectedItem());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(parent, "Bed number must be a number.", "Validation error",
                        JOptionPane.WARNING_MESSAGE);
            }
        }
        return null;
    }

    private static void selectItem(JComboBox<LookupItem> comboBox, int id) {
        for (int index = 0; index < comboBox.getItemCount(); index++) {
            LookupItem item = comboBox.getItemAt(index);
            if (item.id == id) {
                comboBox.setSelectedIndex(index);
                return;
            }
        }
    }

    private static class LookupItem {
        private final int id;
        private final String label;

        private LookupItem(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label + " #" + id;
        }
    }
}
