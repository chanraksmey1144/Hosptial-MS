package hospitalms.view;

import hospitalms.dao.UserDAO;
import hospitalms.model.User;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class UserForm extends JFrame {

    JTextField txtUsername, txtFullname, txtEmail;
    JPasswordField txtPassword;
    JComboBox<String> cbRole;

    JTable table;
    DefaultTableModel model;

    UserDAO dao = new UserDAO();
    private JPanel contentPanel;

    public UserForm() { this(true); }

    public UserForm(boolean standalone) {
        setTitle("User Management");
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

        JLabel lblUsername = new JLabel("Username");
        txtUsername = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(lblUsername, gbc);
        gbc.gridx = 1;
        formPanel.add(txtUsername, gbc);

        JLabel lblPassword = new JLabel("Password");
        txtPassword = new JPasswordField(15);
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(lblPassword, gbc);
        gbc.gridx = 1;
        formPanel.add(txtPassword, gbc);

        JLabel lblFullname = new JLabel("Full Name");
        txtFullname = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(lblFullname, gbc);
        gbc.gridx = 1;
        formPanel.add(txtFullname, gbc);

        JLabel lblRole = new JLabel("Role");
        cbRole = new JComboBox<>(new String[]{"Admin", "Receptionist"});
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(lblRole, gbc);
        gbc.gridx = 1;
        formPanel.add(cbRole, gbc);

        JLabel lblEmail = new JLabel("Email");
        txtEmail = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(lblEmail, gbc);
        gbc.gridx = 1;
        formPanel.add(txtEmail, gbc);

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
        JLabel sectionTitle = new JLabel("User Details");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        leftPanel.add(sectionTitle, BorderLayout.NORTH);
        leftPanel.add(formPanel, BorderLayout.CENTER);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        model = new DefaultTableModel(new String[]{"ID","Username","Password","Fullname","Role","Email"},0);
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane sp = new JScrollPane(table);
        sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.setPreferredSize(new Dimension(520, 0));
        tablePanel.add(sp, BorderLayout.CENTER);

        contentPanel.add(leftPanel, BorderLayout.WEST);
        contentPanel.add(tablePanel, BorderLayout.CENTER);

        loadTable();

        // Populate inputs when a row is selected
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            txtUsername.setText(model.getValueAt(row, 1).toString());
            txtPassword.setText(model.getValueAt(row, 2).toString());
            txtFullname.setText(model.getValueAt(row, 3).toString());
            cbRole.setSelectedItem(model.getValueAt(row, 4).toString());
            txtEmail.setText(model.getValueAt(row, 5).toString());
        });

        btnAdd.addActionListener(e -> {
            User u = new User(
                    txtUsername.getText(),
                    new String(txtPassword.getPassword()),
                    txtFullname.getText(),
                    cbRole.getSelectedItem().toString(),
                    txtEmail.getText()
            );

            if (dao.addUser(u)) {
                JOptionPane.showMessageDialog(this, "User Added");
                loadTable();
            }
        });

        btnUpdate.addActionListener(e -> updateUser());
        btnDelete.addActionListener(e -> deleteUser());
    }

    public JPanel getContentPanel() { return contentPanel; }
    public void refresh() { loadTable(); }

    void loadTable() {

        model.setRowCount(0);

        List<User> list = dao.getAllUsers();

        for (User u : list) {
            model.addRow(new Object[]{
                    u.getId(),
                    u.getUsername(),
                    u.getPassword(),
                    u.getFullname(),
                    u.getRole(),
                    u.getEmail()
            });
        }
    }

    private void updateUser() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        User u = new User(
                id,
                txtUsername.getText(),
                new String(txtPassword.getPassword()),
                txtFullname.getText(),
                cbRole.getSelectedItem().toString(),
                txtEmail.getText()
        );

        if (dao.updateUser(u)) {
            JOptionPane.showMessageDialog(this, "User Updated");
            loadTable();
        }
    }

    private void deleteUser() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        if (dao.deleteUser(id)) {
            JOptionPane.showMessageDialog(this, "User Deleted");
            loadTable();
        }
    }
}

