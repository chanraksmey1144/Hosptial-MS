package hospitalms.view;

import hospitalms.dao.BillingDAO;
import hospitalms.model.Billing;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class BillingForm extends JFrame {
    JTextField txtPatientId, txtDoctorId, txtService, txtAmount, txtDate;
    JComboBox<String> cbStatus;

    JTable table;
    DefaultTableModel model;

    BillingDAO dao = new BillingDAO();
    private JPanel contentPanel;
    public BillingForm() { this(true); }
    public BillingForm(boolean standalone) {
        setTitle("Billing System");
        setSize(800, 500);
        setLocationRelativeTo(null);
        buildUI();
        if (standalone) {
            setContentPane(contentPanel);
            setVisible(true);
        }
    }
    private void buildUI() {
        contentPanel = new JPanel(new BorderLayout(16, 16));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        contentPanel.setBackground(new Color(250, 250, 250));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblPatientId = new JLabel("Patient ID");
        txtPatientId = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(lblPatientId, gbc);
        gbc.gridx = 1;
        formPanel.add(txtPatientId, gbc);

        JLabel lblDoctorId = new JLabel("Doctor ID");
        txtDoctorId = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(lblDoctorId, gbc);
        gbc.gridx = 1;
        formPanel.add(txtDoctorId, gbc);

        JLabel lblService = new JLabel("Service");
        txtService = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(lblService, gbc);
        gbc.gridx = 1;
        formPanel.add(txtService, gbc);

        JLabel lblAmount = new JLabel("Amount");
        txtAmount = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(lblAmount, gbc);
        gbc.gridx = 1;
        formPanel.add(txtAmount, gbc);

        JLabel lblDate = new JLabel("Date");
        txtDate = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(lblDate, gbc);
        gbc.gridx = 1;
        formPanel.add(txtDate, gbc);

        JLabel lblStatus = new JLabel("Status");
        cbStatus = new JComboBox<>(new String[]{"Paid", "Unpaid"});
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(lblStatus, gbc);
        gbc.gridx = 1;
        formPanel.add(cbStatus, gbc);

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionsPanel.setOpaque(false);
        actionsPanel.add(btnAdd);
        actionsPanel.add(btnUpdate);
        actionsPanel.add(btnDelete);
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        formPanel.add(actionsPanel, gbc);

        JPanel leftPanel = new JPanel(new BorderLayout(12, 12));
        leftPanel.setOpaque(false);
        JLabel sectionTitle = new JLabel("Billing Details");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        leftPanel.add(sectionTitle, BorderLayout.NORTH);
        leftPanel.add(formPanel, BorderLayout.CENTER);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        model = new DefaultTableModel(new String[]{"ID", "Patient", "Doctor", "Service", "Amount", "Date", "Status"}, 0);
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane sp = new JScrollPane(table);
        sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.setPreferredSize(new Dimension(520, 0));
        tablePanel.add(sp, BorderLayout.CENTER);

        contentPanel.add(leftPanel, BorderLayout.WEST);
        contentPanel.add(tablePanel, BorderLayout.CENTER);

        load();
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            txtPatientId.setText(model.getValueAt(row, 1).toString());
            txtDoctorId.setText(model.getValueAt(row, 2).toString());
            txtService.setText(model.getValueAt(row, 3).toString());
            txtAmount.setText(model.getValueAt(row, 4).toString());
            txtDate.setText(model.getValueAt(row, 5).toString());
            cbStatus.setSelectedItem(model.getValueAt(row, 6).toString());
        });

        btnAdd.addActionListener(e -> {
            Billing b = new Billing(
                    Integer.parseInt(txtPatientId.getText()),
                    Integer.parseInt(txtDoctorId.getText()),
                    txtService.getText(),
                    Double.parseDouble(txtAmount.getText()),
                    txtDate.getText(),
                    cbStatus.getSelectedItem().toString()
            );

            if (dao.addBilling(b)) {
                JOptionPane.showMessageDialog(this, "Billing Added");
                load();
            }
        });
        btnUpdate.addActionListener(e -> updateBilling());
        btnDelete.addActionListener(e -> deleteBilling());
    }

    public JPanel getContentPanel() { return contentPanel; }
    public void refresh() { load(); }

    void load() {

        model.setRowCount(0);

        List<Billing> list = dao.getAll();

        for (Billing b : list) {

            model.addRow(new Object[]{
                    b.getId(),
                    b.getPatientId(),
                    b.getDoctorId(),
                    b.getService(),
                    b.getAmount(),
                    b.getDate(),
                    b.getStatus()
            });
        }
    }

    private void updateBilling() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        Billing b = new Billing(
                Integer.parseInt(model.getValueAt(row, 0).toString()),
                Integer.parseInt(txtPatientId.getText()),
                Integer.parseInt(txtDoctorId.getText()),
                txtService.getText(),
                Double.parseDouble(txtAmount.getText()),
                txtDate.getText(),
                cbStatus.getSelectedItem().toString()
        );

        if (dao.updateBilling(b)) {
            JOptionPane.showMessageDialog(this, "Billing Updated");
            load();
        }
    }

    private void deleteBilling() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        if (dao.deleteBilling(id)) {
            JOptionPane.showMessageDialog(this, "Billing Deleted");
            load();
        }
    }
}
