package hospitalms.view;

import hospitalms.dao.DoctorDAO;
import hospitalms.model.Doctor;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DoctorForm extends JFrame {

    private JTextField txtName, txtSpecialization, txtPhone;
    private JComboBox<String> cbGender;
    private JTable table;
    private DefaultTableModel model;

    private DoctorDAO dao = new DoctorDAO();
    private JPanel contentPanel;

    public DoctorForm() { this(true); }

    public DoctorForm(boolean standalone) {
        setTitle("Doctor Management");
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

        JLabel lblSpec = new JLabel("Specialization");
        txtSpecialization = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(lblSpec, gbc);
        gbc.gridx = 1;
        formPanel.add(txtSpecialization, gbc);

        JLabel lblPhone = new JLabel("Phone");
        txtPhone = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(lblPhone, gbc);
        gbc.gridx = 1;
        formPanel.add(txtPhone, gbc);

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionsPanel.setOpaque(false);
        actionsPanel.add(btnAdd);
        actionsPanel.add(btnUpdate);
        actionsPanel.add(btnDelete);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        formPanel.add(actionsPanel, gbc);

        JPanel leftPanel = new JPanel(new BorderLayout(12, 12));
        leftPanel.setOpaque(false);
        JLabel sectionTitle = new JLabel("Doctor Details");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        leftPanel.add(sectionTitle, BorderLayout.NORTH);
        leftPanel.add(formPanel, BorderLayout.CENTER);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        model = new DefaultTableModel(
                new String[]{"ID", "Name", "Gender", "Specialization", "Phone"}, 0);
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
            txtSpecialization.setText(model.getValueAt(row, 3).toString());
            txtPhone.setText(model.getValueAt(row, 4).toString());
        });

        // ACTIONS
        btnAdd.addActionListener(e -> addDoctor());
        btnUpdate.addActionListener(e -> updateDoctor());
        btnDelete.addActionListener(e -> deleteDoctor());
    }

    public JPanel getContentPanel() { return contentPanel; }
    public void refresh() { loadTable(); }

    private void addDoctor() {

        Doctor d = new Doctor(
                txtName.getText(),
                cbGender.getSelectedItem().toString(),
                txtSpecialization.getText(),
                txtPhone.getText()
        );

        if (dao.addDoctor(d)) {
            JOptionPane.showMessageDialog(this, "Doctor Added");
            loadTable();
        }
    }

    private void updateDoctor() {

        int row = table.getSelectedRow();

        if (row == -1) return;

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        Doctor d = new Doctor(
                id,
                txtName.getText(),
                cbGender.getSelectedItem().toString(),
                txtSpecialization.getText(),
                txtPhone.getText()
        );

        if (dao.updateDoctor(d)) {
            JOptionPane.showMessageDialog(this, "Doctor Updated");
            loadTable();
        }
    }

    private void deleteDoctor() {

        int row = table.getSelectedRow();

        if (row == -1) return;

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        if (dao.deleteDoctor(id)) {
            JOptionPane.showMessageDialog(this, "Doctor Deleted");
            loadTable();
        }
    }

    private void loadTable() {

        model.setRowCount(0);

        List<Doctor> list = dao.getAllDoctors();

        for (Doctor d : list) {

            model.addRow(new Object[]{
                    d.getId(),
                    d.getName(),
                    d.getGender(),
                    d.getSpecialization(),
                    d.getPhone()
            });
        }
    }
}
