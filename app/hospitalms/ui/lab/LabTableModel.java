package hospitalms.ui.lab;

import javax.swing.table.DefaultTableModel;

public class LabTableModel extends DefaultTableModel {
    public LabTableModel() {
        super(new String[]{"ID", "Test Name", "Patient", "Doctor", "Date", "Status"}, 0);
    }
}
