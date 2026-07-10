package hospitalms.ui.pharmacy;

import javax.swing.table.DefaultTableModel;

public class PharmacyTableModel extends DefaultTableModel {
    public PharmacyTableModel() {
        super(new String[]{"ID", "Medicine", "Quantity", "Price", "Expiry Date"}, 0);
    }
}
