package hospitalms.ui.payment;

import javax.swing.table.DefaultTableModel;

public class PaymentTableModel extends DefaultTableModel {
    public PaymentTableModel() {
        super(new String[]{"Billing ID", "Amount", "Method", "Status"}, 0);
    }
}
