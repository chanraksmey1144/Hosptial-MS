package hospitalms.ui.payment;

import hospitalms.controller.BillingController;
import hospitalms.controller.PaymentController;
import hospitalms.domain.Payment;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PaymentPanel extends JPanel {
    private final PaymentController controller = new PaymentController();
    private final BillingController billingController = new BillingController();
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"ID", "Billing", "Amount", "Method", "Status"}, 0);
    private final JTable table = new JTable(tableModel);
    private List<Payment> payments = new ArrayList<>();

    public PaymentPanel() {
        setLayout(new BorderLayout());
        buildUI();
        refreshTable();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        header.setBackground(Color.WHITE);

        JLabel title = new JLabel("Payment Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> createPayment());
        editButton.addActionListener(e -> editSelectedPayment());
        deleteButton.addActionListener(e -> deleteSelectedPayment());
        refreshButton.addActionListener(e -> refreshTable());

        actions.add(addButton);
        actions.add(editButton);
        actions.add(deleteButton);
        actions.add(refreshButton);
        header.add(actions, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        table.setFillsViewportHeight(true);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        payments = controller.getPayments();
        for (Payment payment : payments) {
            tableModel.addRow(new Object[]{
                    payment.getId(),
                    displayBilling(payment),
                    payment.getAmount(),
                    payment.getPaymentMethod(),
                    payment.getStatus()
            });
        }
    }

    public void openAddPaymentDialog() {
        createPayment();
    }

    private void createPayment() {
        Payment payment = PaymentDialog.showPaymentDialog((JFrame) SwingUtilities.getWindowAncestor(this), null, billingController.getBillings());
        if (payment != null) {
            try {
                if (controller.createPayment(payment)) {
                    refreshTable();
                    JOptionPane.showMessageDialog(this, "Payment record created.");
                } else {
                    showError("Unable to create payment.");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void editSelectedPayment() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a payment first.");
            return;
        }
        Payment existing = payments.get(table.convertRowIndexToModel(selectedRow));
        Payment updated = PaymentDialog.showPaymentDialog((JFrame) SwingUtilities.getWindowAncestor(this), existing, billingController.getBillings());
        if (updated != null) {
            updated.setId(existing.getId());
            try {
                if (controller.updatePayment(updated)) {
                    refreshTable();
                    JOptionPane.showMessageDialog(this, "Payment record updated.");
                } else {
                    showError("Unable to update payment.");
                }
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void deleteSelectedPayment() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a payment first.");
            return;
        }
        Payment existing = payments.get(table.convertRowIndexToModel(selectedRow));
        if (JOptionPane.showConfirmDialog(this, "Delete payment for " + displayBilling(existing) + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (controller.deletePayment(existing.getId())) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Payment deleted.");
            } else {
                showError("Unable to delete payment.");
            }
        }
    }

    private String displayBilling(Payment payment) {
        String summary = payment.getBillingSummary();
        return summary == null || summary.isBlank() ? "Bill #" + payment.getBillingId() : summary;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
