package hospitalms.ui.ward;

import hospitalms.controller.AdmissionController;
import hospitalms.controller.PatientController;
import hospitalms.controller.WardController;
import hospitalms.domain.Admission;
import hospitalms.domain.Ward;
import hospitalms.domain.WardOccupancy;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class WardPanel extends JPanel {
    private final WardController controller = new WardController();
    private final AdmissionController admissionController = new AdmissionController();
    private final PatientController patientController = new PatientController();

    private final DefaultTableModel wardTableModel = readOnlyModel(new String[]{"ID", "Name", "Capacity", "Type"});
    private final JTable wardTable = new JTable(wardTableModel);
    private final DefaultTableModel admissionTableModel = readOnlyModel(new String[]{
        "ID", "Patient", "Ward", "Bed", "Admitted", "Discharged", "Diagnosis", "Status"
    });
    private final JTable admissionTable = new JTable(admissionTableModel);
    private final DefaultTableModel occupancyTableModel = readOnlyModel(new String[]{
        "Ward", "Type", "Capacity", "Occupied", "Available"
    });
    private final JTable occupancyTable = new JTable(occupancyTableModel);

    private List<Ward> wards = new ArrayList<>();
    private List<Admission> admissions = new ArrayList<>();

    public WardPanel() {
        setLayout(new BorderLayout());
        buildUI();
        refreshAll();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        header.setBackground(Color.WHITE);

        JLabel title = new JLabel("Ward & Inpatient Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Wards", createWardManagementPanel());
        tabs.addTab("Admissions", createAdmissionManagementPanel());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createWardManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> createWard());
        editButton.addActionListener(e -> editSelectedWard());
        deleteButton.addActionListener(e -> deleteSelectedWard());
        refreshButton.addActionListener(e -> refreshAll());

        actions.add(addButton);
        actions.add(editButton);
        actions.add(deleteButton);
        actions.add(refreshButton);
        panel.add(actions, BorderLayout.NORTH);

        configureTable(wardTable);
        panel.add(new JScrollPane(wardTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAdmissionManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton admitButton = new JButton("Admit");
        JButton editButton = new JButton("Edit");
        JButton dischargeButton = new JButton("Discharge");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");

        admitButton.addActionListener(e -> createAdmission());
        editButton.addActionListener(e -> editSelectedAdmission());
        dischargeButton.addActionListener(e -> dischargeSelectedAdmission());
        deleteButton.addActionListener(e -> deleteSelectedAdmission());
        refreshButton.addActionListener(e -> refreshAdmissionsData());

        actions.add(admitButton);
        actions.add(editButton);
        actions.add(dischargeButton);
        actions.add(deleteButton);
        actions.add(refreshButton);
        panel.add(actions, BorderLayout.NORTH);

        configureTable(occupancyTable);
        configureTable(admissionTable);

        JPanel occupancyPanel = new JPanel(new BorderLayout());
        JLabel occupancyTitle = new JLabel("Bed Occupancy");
        occupancyTitle.setBorder(BorderFactory.createEmptyBorder(0, 8, 6, 8));
        occupancyPanel.add(occupancyTitle, BorderLayout.NORTH);
        occupancyPanel.add(new JScrollPane(occupancyTable), BorderLayout.CENTER);

        JPanel admissionsPanel = new JPanel(new BorderLayout());
        JLabel admissionsTitle = new JLabel("Admissions");
        admissionsTitle.setBorder(BorderFactory.createEmptyBorder(0, 8, 6, 8));
        admissionsPanel.add(admissionsTitle, BorderLayout.NORTH);
        admissionsPanel.add(new JScrollPane(admissionTable), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, occupancyPanel, admissionsPanel);
        splitPane.setResizeWeight(0.35);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    private void configureTable(JTable table) {
        table.setFillsViewportHeight(true);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
    }

    private void refreshAll() {
        refreshWardTable();
        refreshAdmissionsData();
    }

    private void refreshWardTable() {
        wardTableModel.setRowCount(0);
        wards = controller.getWards();
        for (Ward ward : wards) {
            wardTableModel.addRow(new Object[]{
                ward.getId(),
                ward.getName(),
                ward.getCapacity(),
                ward.getType()
            });
        }
    }

    private void refreshAdmissionsData() {
        refreshOccupancyTable();
        refreshAdmissionTable();
    }

    private void refreshOccupancyTable() {
        occupancyTableModel.setRowCount(0);
        for (WardOccupancy occupancy : admissionController.getWardOccupancy()) {
            occupancyTableModel.addRow(new Object[]{
                occupancy.getWardName(),
                occupancy.getWardType(),
                occupancy.getCapacity(),
                occupancy.getOccupiedBeds(),
                occupancy.getAvailableBeds()
            });
        }
    }

    private void refreshAdmissionTable() {
        admissionTableModel.setRowCount(0);
        admissions = admissionController.getAdmissions();
        for (Admission admission : admissions) {
            admissionTableModel.addRow(new Object[]{
                admission.getId(),
                displayName(admission.getPatientName(), admission.getPatientId()),
                displayName(admission.getWardName(), admission.getWardId()),
                admission.getBedNumber(),
                admission.getAdmissionDate(),
                admission.getDischargeDate() == null ? "" : admission.getDischargeDate(),
                admission.getDiagnosis() == null ? "" : admission.getDiagnosis(),
                admission.getStatus()
            });
        }
    }

    public void openAddWardDialog() {
        createWard();
    }

    private void createWard() {
        Ward ward = WardDialog.showWardDialog((JFrame) SwingUtilities.getWindowAncestor(this), null);
        if (ward != null) {
            try {
                if (controller.createWard(ward)) {
                    refreshAll();
                    JOptionPane.showMessageDialog(this, "Ward created successfully.");
                } else {
                    showError("Unable to create ward.");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void editSelectedWard() {
        int selectedRow = wardTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a ward first.");
            return;
        }
        Ward existing = wards.get(wardTable.convertRowIndexToModel(selectedRow));
        Ward updated = WardDialog.showWardDialog((JFrame) SwingUtilities.getWindowAncestor(this), existing);
        if (updated != null) {
            updated.setId(existing.getId());
            try {
                if (controller.updateWard(updated)) {
                    refreshAll();
                    JOptionPane.showMessageDialog(this, "Ward updated successfully.");
                } else {
                    showError("Unable to update ward.");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void deleteSelectedWard() {
        int selectedRow = wardTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a ward first.");
            return;
        }
        Ward existing = wards.get(wardTable.convertRowIndexToModel(selectedRow));
        int result = JOptionPane.showConfirmDialog(this, "Delete ward " + existing.getName() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            try {
                if (controller.deleteWard(existing.getId())) {
                    refreshAll();
                    JOptionPane.showMessageDialog(this, "Ward deleted.");
                } else {
                    showError("Unable to delete ward. Historical admissions may still reference it.");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void createAdmission() {
        Admission admission = AdmissionDialog.showAdmissionDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this),
                null,
                patientController.getPatients(),
                controller.getWards());
        if (admission != null) {
            try {
                if (admissionController.createAdmission(admission)) {
                    refreshAdmissionsData();
                    JOptionPane.showMessageDialog(this, "Patient admitted.");
                } else {
                    showError("Unable to admit patient.");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void editSelectedAdmission() {
        int selectedRow = admissionTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select an admission first.");
            return;
        }
        Admission existing = admissions.get(admissionTable.convertRowIndexToModel(selectedRow));
        Admission updated = AdmissionDialog.showAdmissionDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this),
                existing,
                patientController.getPatients(),
                controller.getWards());
        if (updated != null) {
            updated.setId(existing.getId());
            try {
                if (admissionController.updateAdmission(updated)) {
                    refreshAdmissionsData();
                    JOptionPane.showMessageDialog(this, "Admission updated.");
                } else {
                    showError("Unable to update admission.");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void dischargeSelectedAdmission() {
        int selectedRow = admissionTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select an admission first.");
            return;
        }
        Admission existing = admissions.get(admissionTable.convertRowIndexToModel(selectedRow));
        if (!"Admitted".equals(existing.getStatus())) {
            JOptionPane.showMessageDialog(this, "Only active admissions can be discharged.");
            return;
        }
        String dischargeDate = JOptionPane.showInputDialog(this, "Discharge date:", LocalDate.now().toString());
        if (dischargeDate == null) {
            return;
        }
        try {
            if (admissionController.dischargeAdmission(existing.getId(), dischargeDate.trim())) {
                refreshAdmissionsData();
                JOptionPane.showMessageDialog(this, "Patient discharged.");
            } else {
                showError("Unable to discharge patient.");
            }
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteSelectedAdmission() {
        int selectedRow = admissionTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select an admission first.");
            return;
        }
        Admission existing = admissions.get(admissionTable.convertRowIndexToModel(selectedRow));
        int result = JOptionPane.showConfirmDialog(this,
                "Delete admission record for " + displayName(existing.getPatientName(), existing.getPatientId()) + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            try {
                if (admissionController.deleteAdmission(existing.getId())) {
                    refreshAdmissionsData();
                    JOptionPane.showMessageDialog(this, "Admission deleted.");
                } else {
                    showError("Unable to delete admission.");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private String displayName(String name, int id) {
        if (name == null || name.isBlank()) {
            return "#" + id;
        }
        return name + " #" + id;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
