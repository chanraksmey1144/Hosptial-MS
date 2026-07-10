package hospitalms.ui.ward;

import hospitalms.domain.Ward;
import java.awt.GridLayout;
import javax.swing.*;

public class WardDialog {
    public static Ward showWardDialog(JFrame parent, Ward existing) {
        JTextField nameField = new JTextField();
        JTextField capacityField = new JTextField();
        JComboBox<String> typeField = new JComboBox<>(new String[]{"General", "ICU", "Maternity", "Emergency"});

        if (existing != null) {
            nameField.setText(existing.getName());
            capacityField.setText(String.valueOf(existing.getCapacity()));
            typeField.setSelectedItem(existing.getType());
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Ward Name:")); panel.add(nameField);
        panel.add(new JLabel("Capacity:")); panel.add(capacityField);
        panel.add(new JLabel("Type:")); panel.add(typeField);

        int result = JOptionPane.showConfirmDialog(parent, panel, existing == null ? "Add Ward" : "Edit Ward", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                int capacity = Integer.parseInt(capacityField.getText().trim());
                return new Ward(nameField.getText().trim(), capacity, (String) typeField.getSelectedItem());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(parent, "Capacity must be a number.", "Validation error", JOptionPane.WARNING_MESSAGE);
            }
        }
        return null;
    }
}
