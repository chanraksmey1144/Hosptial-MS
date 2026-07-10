package hospitalms.ui.user;

import hospitalms.controller.UserController;
import hospitalms.model.User;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class UserPanel extends JPanel {
    private final UserController controller = new UserController();
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"ID", "Username", "Full Name", "Role", "Email"}, 0);
    private final JTable table = new JTable(tableModel);
    private List<User> users = new ArrayList<>();

    public UserPanel() {
        setLayout(new BorderLayout());
        buildUI();
        refreshTable();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        header.setBackground(Color.WHITE);

        JLabel title = new JLabel("User Administration");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> createUser());
        editButton.addActionListener(e -> editSelectedUser());
        deleteButton.addActionListener(e -> deleteSelectedUser());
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

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        users = controller.getUsers();
        for (User user : users) {
            tableModel.addRow(new Object[]{
                    user.getId(),
                    user.getUsername(),
                    user.getFullname(),
                    user.getRole(),
                    user.getEmail()
            });
        }
    }

    private void createUser() {
        User user = showUserDialog(null);
        if (user != null) {
            if (controller.createUser(user)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "User created successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Unable to create user.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editSelectedUser() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a user first.");
            return;
        }
        User existing = users.get(selectedRow);
        User updated = showUserDialog(existing);
        if (updated != null) {
            updated.setId(existing.getId());
            if (updated.getPassword() == null || updated.getPassword().isBlank()) {
                updated.setPassword(existing.getPassword());
            }
            if (controller.updateUser(updated)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "User updated successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Unable to update user.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedUser() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a user first.");
            return;
        }
        User existing = users.get(selectedRow);
        if (JOptionPane.showConfirmDialog(this, "Delete user " + existing.getUsername() + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (controller.deleteUser(existing.getId())) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "User deleted.");
            } else {
                JOptionPane.showMessageDialog(this, "Unable to delete user.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private User showUserDialog(User existing) {
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JTextField fullnameField = new JTextField();
        JTextField roleField = new JTextField();
        JTextField emailField = new JTextField();

        if (existing != null) {
            usernameField.setText(existing.getUsername());
            fullnameField.setText(existing.getFullname());
            roleField.setText(existing.getRole());
            emailField.setText(existing.getEmail());
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Username:")); panel.add(usernameField);
        panel.add(new JLabel("Password:")); panel.add(passwordField);
        panel.add(new JLabel("Full Name:")); panel.add(fullnameField);
        panel.add(new JLabel("Role:")); panel.add(roleField);
        panel.add(new JLabel("Email:")); panel.add(emailField);

        int result = JOptionPane.showConfirmDialog(this, panel, existing == null ? "Add User" : "Edit User", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            return new User(usernameField.getText().trim(), new String(passwordField.getPassword()).trim(), fullnameField.getText().trim(), roleField.getText().trim(), emailField.getText().trim());
        }
        return null;
    }
}
