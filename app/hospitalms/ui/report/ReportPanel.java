package hospitalms.ui.report;

import hospitalms.controller.ReportController;
import hospitalms.domain.Report;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ReportPanel extends JPanel {
    private final ReportController controller = new ReportController();
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"ID", "Title", "Generated At"}, 0);
    private final JTable table = new JTable(tableModel);
    private List<Report> reports = new ArrayList<>();

    public ReportPanel() {
        setLayout(new BorderLayout());
        buildUI();
        refreshTable();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        header.setBackground(Color.WHITE);

        JLabel title = new JLabel("Reports");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> createReport());
        editButton.addActionListener(e -> editSelectedReport());
        deleteButton.addActionListener(e -> deleteSelectedReport());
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
        reports = controller.getReports();
        for (Report report : reports) {
            tableModel.addRow(new Object[]{report.getId(), report.getTitle(), report.getGeneratedAt()});
        }
    }

    private void createReport() {
        Report report = showReportDialog(null);
        if (report != null) {
            if (controller.createReport(report)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Report created successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Unable to create report.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editSelectedReport() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a report first.");
            return;
        }
        Report existing = reports.get(selectedRow);
        Report updated = showReportDialog(existing);
        if (updated != null) {
            updated.setId(existing.getId());
            if (controller.updateReport(updated)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Report updated successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Unable to update report.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedReport() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a report first.");
            return;
        }
        Report existing = reports.get(selectedRow);
        if (JOptionPane.showConfirmDialog(this, "Delete report " + existing.getTitle() + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (controller.deleteReport(existing.getId())) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Report deleted.");
            } else {
                JOptionPane.showMessageDialog(this, "Unable to delete report.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Report showReportDialog(Report existing) {
        JTextField titleField = new JTextField();
        JTextArea contentArea = new JTextArea(6, 24);
        JTextField generatedAtField = new JTextField();

        if (existing != null) {
            titleField.setText(existing.getTitle());
            contentArea.setText(existing.getContent());
            generatedAtField.setText(existing.getGeneratedAt());
        }

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel fields = new JPanel(new GridLayout(0, 2, 8, 8));
        fields.add(new JLabel("Title:")); fields.add(titleField);
        fields.add(new JLabel("Generated At:")); fields.add(generatedAtField);
        panel.add(fields, BorderLayout.NORTH);
        panel.add(new JLabel("Content:"), BorderLayout.CENTER);
        panel.add(new JScrollPane(contentArea), BorderLayout.SOUTH);

        int result = JOptionPane.showConfirmDialog(this, panel, existing == null ? "Add Report" : "Edit Report", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            return new Report(titleField.getText().trim(), contentArea.getText().trim(), generatedAtField.getText().trim());
        }
        return null;
    }
}
