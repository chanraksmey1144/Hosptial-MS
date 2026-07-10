package hospitalms.ui.appointment;

import javax.swing.table.DefaultTableModel;

public class AppointmentTableModel extends DefaultTableModel {
    public AppointmentTableModel() {
        super(new String[]{"ID", "Patient", "Doctor", "Date", "Time", "Status"}, 0);
    }
}
