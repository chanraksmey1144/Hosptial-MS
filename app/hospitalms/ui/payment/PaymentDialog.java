package hospitalms.ui.payment;

import hospitalms.domain.Payment;
import hospitalms.model.Billing;
import hospitalms.ui.components.LookupItem;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.*;

public class PaymentDialog {
    public static Payment showPaymentDialog(JFrame parent, Payment existing, List<Billing> billings) {
        JComboBox<LookupItem> billingField = new JComboBox<>();
        for (Billing billing : billings) {
            billingField.addItem(new LookupItem(billing.getId(), billingLabel(billing)));
        }
        JTextField amountField = new JTextField();
        JComboBox<String> methodField = new JComboBox<>(new String[]{"Cash", "Card", "Insurance"});
        JComboBox<String> statusField = new JComboBox<>(new String[]{"Completed", "Pending", "Refunded", "Cancelled"});

        if (existing != null) {
            selectItem(billingField, existing.getBillingId());
            amountField.setText(String.valueOf(existing.getAmount()));
            methodField.setSelectedItem(existing.getPaymentMethod());
            statusField.setSelectedItem(existing.getStatus());
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Billing:")); panel.add(billingField);
        panel.add(new JLabel("Amount:")); panel.add(amountField);
        panel.add(new JLabel("Payment Method:")); panel.add(methodField);
        panel.add(new JLabel("Status:")); panel.add(statusField);

        int result = JOptionPane.showConfirmDialog(parent, panel, existing == null ? "Add Payment" : "Edit Payment", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                LookupItem billing = (LookupItem) billingField.getSelectedItem();
                if (billing == null) {
                    JOptionPane.showMessageDialog(parent, "Create a billing record before adding payment.", "Validation error", JOptionPane.WARNING_MESSAGE);
                    return null;
                }
                double amount = Double.parseDouble(amountField.getText().trim());
                return new Payment(billing.getId(), amount, (String) methodField.getSelectedItem(), (String) statusField.getSelectedItem());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(parent, "Amount must be a valid number.", "Validation error", JOptionPane.WARNING_MESSAGE);
            }
        }
        return null;
    }

    private static String billingLabel(Billing billing) {
        String patient = billing.getPatientName() == null || billing.getPatientName().isBlank()
                ? "Patient #" + billing.getPatientId()
                : billing.getPatientName();
        return "Bill #" + billing.getId() + " - " + patient + " - " + billing.getService() + " - $" + billing.getAmount();
    }

    private static void selectItem(JComboBox<LookupItem> comboBox, int id) {
        for (int index = 0; index < comboBox.getItemCount(); index++) {
            if (comboBox.getItemAt(index).getId() == id) {
                comboBox.setSelectedIndex(index);
                return;
            }
        }
    }
}
