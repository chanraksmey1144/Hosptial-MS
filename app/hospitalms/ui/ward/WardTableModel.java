package hospitalms.ui.ward;

import javax.swing.table.DefaultTableModel;

public class WardTableModel extends DefaultTableModel {
    public WardTableModel() {
        super(new String[]{"Name", "Capacity", "Type"}, 0);
    }
}
