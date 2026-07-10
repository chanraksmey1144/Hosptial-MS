package hospitalms.ui.patient;

import javax.swing.table.DefaultTableModel;

public class PatientTableModel extends DefaultTableModel {
    public PatientTableModel() {
        super(new String[]{"ID", "Name", "Gender", "Age", "Phone", "Address"}, 0);
    }
}
