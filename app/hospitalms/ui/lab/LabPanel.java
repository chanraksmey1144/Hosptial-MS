package hospitalms.ui.lab;

import hospitalms.controller.LabController;
import hospitalms.controller.PatientController;
import hospitalms.domain.LabResult;
import hospitalms.domain.LabTest;
import hospitalms.model.Patient;
import hospitalms.ui.components.LookupItem;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class LabPanel extends JPanel {
    private final LabController controller = new LabController();
    private final PatientController patientController = new PatientController();
    private final DefaultTableModel testModel = new DefaultTableModel(new String[]{"ID", "Test Name", "Cost"}, 0);
    private final DefaultTableModel resultModel = new DefaultTableModel(new String[]{"ID", "Test", "Patient", "Result", "Remarks"}, 0);
    private final JTable testTable = new JTable(testModel);
    private final JTable resultTable = new JTable(resultModel);
    private List<LabTest> tests = new ArrayList<>();
    private List<LabResult> results = new ArrayList<>();

    public LabPanel() {
        setLayout(new BorderLayout());
        buildUI();
        refreshTables();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        header.setBackground(Color.WHITE);

        JLabel title = new JLabel("Laboratory Records");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshTables());
        header.add(refreshButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(2, 1, 12, 12));
        content.add(createTestPanel());
        content.add(createResultPanel());
        add(content, BorderLayout.CENTER);
    }

    private JPanel createTestPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Lab Tests"));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton addTest = new JButton("Add Test");
        JButton editTest = new JButton("Edit Test");
        JButton deleteTest = new JButton("Delete Test");
        addTest.addActionListener(e -> createLabTest());
        editTest.addActionListener(e -> editSelectedLabTest());
        deleteTest.addActionListener(e -> deleteSelectedLabTest());
        actions.add(addTest);
        actions.add(editTest);
        actions.add(deleteTest);
        panel.add(actions, BorderLayout.NORTH);

        testTable.setFillsViewportHeight(true);
        testTable.setRowHeight(26);
        testTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        testTable.setAutoCreateRowSorter(true);
        panel.add(new JScrollPane(testTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createResultPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Lab Results"));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton addResult = new JButton("Add Result");
        JButton editResult = new JButton("Edit Result");
        JButton deleteResult = new JButton("Delete Result");
        addResult.addActionListener(e -> createLabResult());
        editResult.addActionListener(e -> editSelectedLabResult());
        deleteResult.addActionListener(e -> deleteSelectedLabResult());
        actions.add(addResult);
        actions.add(editResult);
        actions.add(deleteResult);
        panel.add(actions, BorderLayout.NORTH);

        resultTable.setFillsViewportHeight(true);
        resultTable.setRowHeight(26);
        resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultTable.setAutoCreateRowSorter(true);
        panel.add(new JScrollPane(resultTable), BorderLayout.CENTER);
        return panel;
    }

    private void refreshTables() {
        testModel.setRowCount(0);
        resultModel.setRowCount(0);

        tests = controller.getLabTests();
        for (LabTest test : tests) {
            testModel.addRow(new Object[]{test.getId(), test.getTestName(), test.getCost()});
        }

        results = controller.getLabResults();
        for (LabResult result : results) {
            resultModel.addRow(new Object[]{
                result.getId(),
                displayName(result.getTestName(), result.getTestId()),
                displayName(result.getPatientName(), result.getPatientId()),
                result.getResult(),
                result.getRemarks()
            });
        }
    }

    private void createLabTest() {
        LabTest labTest = showLabTestDialog(null);
        if (labTest != null) {
            try {
                if (controller.createLabTest(labTest)) {
                    refreshTables();
                    JOptionPane.showMessageDialog(this, "Lab test created successfully.");
                } else {
                    showError("Unable to create lab test.");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void editSelectedLabTest() {
        int selectedRow = testTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a lab test first.");
            return;
        }
        LabTest existing = tests.get(testTable.convertRowIndexToModel(selectedRow));
        LabTest updated = showLabTestDialog(existing);
        if (updated != null) {
            updated.setId(existing.getId());
            try {
                if (controller.updateLabTest(updated)) {
                    refreshTables();
                    JOptionPane.showMessageDialog(this, "Lab test updated successfully.");
                } else {
                    showError("Unable to update lab test.");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void deleteSelectedLabTest() {
        int selectedRow = testTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a lab test first.");
            return;
        }
        LabTest existing = tests.get(testTable.convertRowIndexToModel(selectedRow));
        if (JOptionPane.showConfirmDialog(this, "Delete lab test " + existing.getTestName() + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (controller.removeLabTest(existing.getId())) {
                refreshTables();
                JOptionPane.showMessageDialog(this, "Lab test deleted.");
            } else {
                showError("Unable to delete lab test. Existing lab results may reference it.");
            }
        }
    }

    private void createLabResult() {
        LabResult labResult = showLabResultDialog(null);
        if (labResult != null) {
            try {
                if (controller.createLabResult(labResult)) {
                    refreshTables();
                    JOptionPane.showMessageDialog(this, "Lab result created successfully.");
                } else {
                    showError("Unable to create lab result.");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void editSelectedLabResult() {
        int selectedRow = resultTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a lab result first.");
            return;
        }
        LabResult existing = results.get(resultTable.convertRowIndexToModel(selectedRow));
        LabResult updated = showLabResultDialog(existing);
        if (updated != null) {
            updated.setId(existing.getId());
            try {
                if (controller.updateLabResult(updated)) {
                    refreshTables();
                    JOptionPane.showMessageDialog(this, "Lab result updated successfully.");
                } else {
                    showError("Unable to update lab result.");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void deleteSelectedLabResult() {
        int selectedRow = resultTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a lab result first.");
            return;
        }
        LabResult existing = results.get(resultTable.convertRowIndexToModel(selectedRow));
        if (JOptionPane.showConfirmDialog(this, "Delete lab result for " + displayName(existing.getPatientName(), existing.getPatientId()) + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (controller.removeLabResult(existing.getId())) {
                refreshTables();
                JOptionPane.showMessageDialog(this, "Lab result deleted.");
            } else {
                showError("Unable to delete lab result.");
            }
        }
    }

    private LabTest showLabTestDialog(LabTest existing) {
        JTextField nameField = new JTextField();
        JTextField costField = new JTextField();
        if (existing != null) {
            nameField.setText(existing.getTestName());
            costField.setText(String.valueOf(existing.getCost()));
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Test Name:")); panel.add(nameField);
        panel.add(new JLabel("Cost:")); panel.add(costField);

        int result = JOptionPane.showConfirmDialog(this, panel, existing == null ? "Add Lab Test" : "Edit Lab Test", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                double cost = Double.parseDouble(costField.getText().trim());
                return new LabTest(nameField.getText().trim(), cost);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid cost.", "Validation error", JOptionPane.WARNING_MESSAGE);
            }
        }
        return null;
    }

    private LabResult showLabResultDialog(LabResult existing) {
        JComboBox<LookupItem> testField = new JComboBox<>();
        for (LabTest test : controller.getLabTests()) {
            testField.addItem(new LookupItem(test.getId(), test.getTestName()));
        }
        JComboBox<LookupItem> patientField = new JComboBox<>();
        for (Patient patient : patientController.getPatients()) {
            patientField.addItem(new LookupItem(patient.getId(), patient.getName()));
        }
        JTextField resultField = new JTextField();
        JTextField remarksField = new JTextField();
        if (existing != null) {
            selectItem(testField, existing.getTestId());
            selectItem(patientField, existing.getPatientId());
            resultField.setText(existing.getResult());
            remarksField.setText(existing.getRemarks());
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Test:")); panel.add(testField);
        panel.add(new JLabel("Patient:")); panel.add(patientField);
        panel.add(new JLabel("Result:")); panel.add(resultField);
        panel.add(new JLabel("Remarks:")); panel.add(remarksField);

        int result = JOptionPane.showConfirmDialog(this, panel, existing == null ? "Add Lab Result" : "Edit Lab Result", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            LookupItem test = (LookupItem) testField.getSelectedItem();
            LookupItem patient = (LookupItem) patientField.getSelectedItem();
            if (test == null || patient == null) {
                showError("Create at least one lab test and one patient before recording results.");
                return null;
            }
            return new LabResult(test.getId(), patient.getId(), resultField.getText().trim(), remarksField.getText().trim());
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
