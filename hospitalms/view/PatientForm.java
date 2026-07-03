package hospitalms.view;

import hospitalms.dao.PatientDAO;
import hospitalms.model.Patient;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PatientForm extends JFrame {

    private JTextField txtName, txtAge, txtPhone, txtAddress;
    private JComboBox<String> cbGender;
    private JTable table;
    private DefaultTableModel model;

    private PatientDAO dao = new PatientDAO();
    private JPanel contentPanel;

    public PatientForm() { this(true); }

    // If standalone==false, do not show a JFrame — caller intends to embed the panel
    public PatientForm(boolean standalone) {
        setTitle("Patient Management");
        setSize(800, 500);
        setLocationRelativeTo(null);

        buildUI();

        if (standalone) {
            setContentPane(contentPanel);
            setVisible(true);
        }
    }

    // Build UI into reusable panel so it can be embedded in Dashboard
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

        JLabel lblName = new JLabel("Name");
        txtName = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(lblName, gbc);
        gbc.gridx = 1;
        formPanel.add(txtName, gbc);

        JLabel lblGender = new JLabel("Gender");
        cbGender = new JComboBox<>(new String[]{"Male", "Female"});
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(lblGender, gbc);
        gbc.gridx = 1;
        formPanel.add(cbGender, gbc);

        JLabel lblAge = new JLabel("Age");
        txtAge = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(lblAge, gbc);
        gbc.gridx = 1;
        formPanel.add(txtAge, gbc);

        JLabel lblPhone = new JLabel("Phone");
        txtPhone = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(lblPhone, gbc);
        gbc.gridx = 1;
        formPanel.add(txtPhone, gbc);

        JLabel lblAddress = new JLabel("Address");
        txtAddress = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(lblAddress, gbc);
        gbc.gridx = 1;
        formPanel.add(txtAddress, gbc);

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionsPanel.setOpaque(false);
        actionsPanel.add(btnAdd);
        actionsPanel.add(btnUpdate);
        actionsPanel.add(btnDelete);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        formPanel.add(actionsPanel, gbc);

        JPanel leftPanel = new JPanel(new BorderLayout(12, 12));
        leftPanel.setOpaque(false);
        JLabel sectionTitle = new JLabel("Patient Details");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        leftPanel.add(sectionTitle, BorderLayout.NORTH);
        leftPanel.add(formPanel, BorderLayout.CENTER);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        model = new DefaultTableModel(new String[]{"ID", "Name", "Gender", "Age", "Phone", "Address"}, 0);
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane sp = new JScrollPane(table);
        sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.setPreferredSize(new Dimension(500, 0));
        tablePanel.add(sp, BorderLayout.CENTER);

        contentPanel.add(leftPanel, BorderLayout.WEST);
        contentPanel.add(tablePanel, BorderLayout.CENTER);

        loadTable();

        // Populate inputs when a row is selected
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            txtName.setText(model.getValueAt(row, 1).toString());
            cbGender.setSelectedItem(model.getValueAt(row, 2).toString());
            txtAge.setText(model.getValueAt(row, 3).toString());
            txtPhone.setText(model.getValueAt(row, 4).toString());
            txtAddress.setText(model.getValueAt(row, 5).toString());
        });

        // ACTIONS
        btnAdd.addActionListener(e -> addPatient());
        btnUpdate.addActionListener(e -> updatePatient());
        btnDelete.addActionListener(e -> deletePatient());
    }

    public JPanel getContentPanel() { return contentPanel; }

    public void refresh() { loadTable(); }

    private void addPatient() {

        Patient p = new Patient(
                txtName.getText(),
                cbGender.getSelectedItem().toString(),
                Integer.parseInt(txtAge.getText()),
                txtPhone.getText(),
                txtAddress.getText()
        );

        if (dao.addPatient(p)) {
            JOptionPane.showMessageDialog(this, "Patient Added");
            loadTable();
        }
    }

    private void updatePatient() {

        int row = table.getSelectedRow();

        if (row == -1) return;

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        Patient p = new Patient(
                id,
                txtName.getText(),
                cbGender.getSelectedItem().toString(),
                Integer.parseInt(txtAge.getText()),
                txtPhone.getText(),
                txtAddress.getText()
        );

        if (dao.updatePatient(p)) {
            JOptionPane.showMessageDialog(this, "Updated");
            loadTable();
        }
    }

    private void deletePatient() {

        int row = table.getSelectedRow();

        if (row == -1) return;

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        if (dao.deletePatient(id)) {
            JOptionPane.showMessageDialog(this, "Deleted");
            loadTable();
        }
    }

    private void loadTable() {

        model.setRowCount(0);

        java.util.List<Patient> list = dao.getAllPatients();

        for (Patient p : list) {

            model.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getGender(),
                    p.getAge(),
                    p.getPhone(),
                    p.getAddress()
            });
        }
    }
}
