package hospitalms.ui.report;

import javax.swing.table.DefaultTableModel;

public class ReportTableModel extends DefaultTableModel {
    public ReportTableModel() {
        super(new String[]{"ID", "Report Type", "Patient", "Doctor", "Date", "Status"}, 0);
    }
}
