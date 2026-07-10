package hospitalms.ui.billing;

import javax.swing.table.DefaultTableModel;

public class BillingTableModel extends DefaultTableModel {
    public BillingTableModel() {
        super(new String[]{"ID", "Patient ID", "Doctor ID", "Service", "Amount", "Date", "Status"}, 0);
    }
}
