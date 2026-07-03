package hospitalms.view;

import hospitalms.dao.AppointmentDAO;
import hospitalms.model.Appointment;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AppointmentForm extends JFrame {
    private JTextField txtPatientId, txtDoctorId, txtDate, txtTime;
    private JComboBox<String> cbStatus;
    private JTable table;
    private DefaultTableModel model;
    private AppointmentDAO dao = new AppointmentDAO();
    private JPanel contentPanel;
    public AppointmentForm() { this(true); }
    public AppointmentForm(boolean standalone) {
        setTitle("Appointment Management");
        setSize(850, 500);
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

        JLabel lblPatient = new JLabel("Patient ID");
        txtPatientId = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(lblPatient, gbc);
        gbc.gridx = 1;
        formPanel.add(txtPatientId, gbc);

        JLabel lblDoctor = new JLabel("Doctor ID");
        txtDoctorId = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(lblDoctor, gbc);
        gbc.gridx = 1;
        formPanel.add(txtDoctorId, gbc);

        JLabel lblDate = new JLabel("Date");
        txtDate = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(lblDate, gbc);
        gbc.gridx = 1;
        formPanel.add(txtDate, gbc);

        JLabel lblTime = new JLabel("Time");
        txtTime = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(lblTime, gbc);
        gbc.gridx = 1;
        formPanel.add(txtTime, gbc);

        JLabel lblStatus = new JLabel("Status");
        cbStatus = new JComboBox<>(new String[]{"Pending", "Completed", "Cancelled"});
        gbc.gridx = 0; gbc.gridy = 4;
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
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        formPanel.add(actionsPanel, gbc);

        JPanel leftPanel = new JPanel(new BorderLayout(12, 12));
        leftPanel.setOpaque(false);
        JLabel sectionTitle = new JLabel("Appointment Details");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        leftPanel.add(sectionTitle, BorderLayout.NORTH);
        leftPanel.add(formPanel, BorderLayout.CENTER);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        model = new DefaultTableModel(
                new String[]{"ID", "Patient ID", "Doctor ID", "Date", "Time", "Status"}, 0);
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
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            txtPatientId.setText(model.getValueAt(row, 1).toString());
            txtDoctorId.setText(model.getValueAt(row, 2).toString());
            txtDate.setText(model.getValueAt(row, 3).toString());
            txtTime.setText(model.getValueAt(row, 4).toString());
            cbStatus.setSelectedItem(model.getValueAt(row, 5).toString());
        });
        btnAdd.addActionListener(e -> addAppointment());
        btnUpdate.addActionListener(e -> updateAppointment());
        btnDelete.addActionListener(e -> deleteAppointment());
    }

    public JPanel getContentPanel() { return contentPanel; }
    public void refresh() { loadTable(); }

    private void addAppointment() {

        Appointment a = new Appointment(
                Integer.parseInt(txtPatientId.getText()),
                Integer.parseInt(txtDoctorId.getText()),
                txtDate.getText(),
                txtTime.getText(),
                cbStatus.getSelectedItem().toString()
        );

        if (dao.addAppointment(a)) {
            JOptionPane.showMessageDialog(this, "Appointment Added");
            loadTable();
        }
    }

    private void updateAppointment() {

        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        Appointment a = new Appointment(
                id,
                Integer.parseInt(txtPatientId.getText()),
                Integer.parseInt(txtDoctorId.getText()),
                txtDate.getText(),
                txtTime.getText(),
                cbStatus.getSelectedItem().toString()
        );

        if (dao.updateAppointment(a)) {
            JOptionPane.showMessageDialog(this, "Updated");
            loadTable();
        }
    }

    private void deleteAppointment() {

        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        if (dao.deleteAppointment(id)) {
            JOptionPane.showMessageDialog(this, "Deleted");
            loadTable();
        }
    }

    private void loadTable() {

        model.setRowCount(0);

        List<Appointment> list = dao.getAllAppointments();

        for (Appointment a : list) {

            model.addRow(new Object[]{
                    a.getId(),
                    a.getPatientId(),
                    a.getDoctorId(),
                    a.getDate(),
                    a.getTime(),
                    a.getStatus()
            });
        }
    }
}
