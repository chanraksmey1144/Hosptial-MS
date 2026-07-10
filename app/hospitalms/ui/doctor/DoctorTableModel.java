package hospitalms.ui.doctor;

import javax.swing.table.DefaultTableModel;

public class DoctorTableModel extends DefaultTableModel {
    public DoctorTableModel() {
        super(new String[]{"ID", "Name", "Specialization", "Phone"}, 0);
    }
}
