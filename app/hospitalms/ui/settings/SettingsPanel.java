package hospitalms.ui.settings;

import hospitalms.service.BackupService;
import hospitalms.service.SettingsService;
import hospitalms.service.TelegramService;
import hospitalms.ui.theme.ThemeAware;
import hospitalms.ui.theme.ThemeManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;

public class SettingsPanel extends JPanel implements ThemeAware {
    private final SettingsService service = new SettingsService();
    private final BackupService backupService = new BackupService();

    private final JComboBox<String> themeField = new JComboBox<>(new String[]{"light", "dark"});
    private final JTextField hospitalNameField = new JTextField();
    private final JTextArea hospitalAddressField = new JTextArea(3, 24);
    private final JTextField hospitalPhoneField = new JTextField();
    private final JTextField hospitalEmailField = new JTextField();
    private final JComboBox<String> currencyField = new JComboBox<>(new String[]{"USD", "KHR", "EUR"});
    private final JSpinner appointmentDurationField = new JSpinner(new SpinnerNumberModel(30, 5, 240, 5));
    private final JSpinner lowStockThresholdField = new JSpinner(new SpinnerNumberModel(10, 1, 10000, 1));
    private final JSpinner occupancyWarningField = new JSpinner(new SpinnerNumberModel(85, 1, 100, 1));
    private final JSpinner billingTaxField = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 100.0, 0.5));
    private final JCheckBox notifyField = new JCheckBox("Enable in-app notifications");
    private final JCheckBox appointmentReminderField = new JCheckBox("Appointment reminders");
    private final JCheckBox lowStockAlertField = new JCheckBox("Low-stock pharmacy alerts");
    private final JCheckBox telegramField = new JCheckBox("Enable Telegram alerts");
    private final JPasswordField telegramTokenField = new JPasswordField();
    private final JTextField telegramChatField = new JTextField();
    private final JCheckBox showTokenField = new JCheckBox("Show token");
    private final JCheckBox autoBackupField = new JCheckBox("Automatic backup reminder");
    private final JComboBox<String> backupFrequencyField = new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly"});
    private final JTextField backupDestinationField = new JTextField();
    private final JLabel statusLabel = new JLabel("Ready");
    private final JLabel previewTitle = new JLabel("Preview");
    private final JLabel previewSubtitle = new JLabel("Theme changes are applied after saving.");
    private final JPanel previewPanel = new JPanel(new BorderLayout(8, 8));
    private JPanel rootPanel;
    private JPanel headerPanel;
    private JTabbedPane tabs;

    public SettingsPanel() {
        setLayout(new BorderLayout());
        ThemeManager.setRole(this, ThemeManager.ROLE_APP);
        buildUI();
        loadSettings();
        applyTheme();
    }

    private void buildUI() {
        hospitalAddressField.setLineWrap(true);
        hospitalAddressField.setWrapStyleWord(true);

        rootPanel = new JPanel(new BorderLayout(0, 16));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        ThemeManager.setRole(rootPanel, ThemeManager.ROLE_APP);

        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("Settings");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        JLabel description = new JLabel("Hospital profile, workflow defaults, alerts, backup, and appearance.");
        ThemeManager.setRole(description, ThemeManager.ROLE_MUTED);
        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(description, BorderLayout.SOUTH);
        rootPanel.add(headerPanel, BorderLayout.NORTH);

        tabs = new JTabbedPane();
        tabs.addTab("Hospital", createHospitalPanel());
        tabs.addTab("Operations", createOperationsPanel());
        tabs.addTab("Notifications", createNotificationsPanel());
        tabs.addTab("Backup", createBackupPanel());
        tabs.addTab("Appearance", createAppearancePanel());
        rootPanel.add(tabs, BorderLayout.CENTER);
        rootPanel.add(createActionBar(), BorderLayout.SOUTH);

        add(rootPanel, BorderLayout.CENTER);
    }

    private JPanel createHospitalPanel() {
        JPanel panel = sectionPanel("Hospital Profile");
        addField(panel, 0, "Hospital Name", hospitalNameField);
        addField(panel, 1, "Address", new JScrollPane(hospitalAddressField));
        addField(panel, 2, "Phone", hospitalPhoneField);
        addField(panel, 3, "Email", hospitalEmailField);
        addField(panel, 4, "Currency", currencyField);
        addFiller(panel, 5);
        return panel;
    }

    private JPanel createOperationsPanel() {
        JPanel panel = sectionPanel("Workflow Defaults");
        addField(panel, 0, "Appointment Slot", withSuffix(appointmentDurationField, "minutes"));
        addField(panel, 1, "Low Stock Alert", withSuffix(lowStockThresholdField, "items"));
        addField(panel, 2, "Ward Occupancy Alert", withSuffix(occupancyWarningField, "%"));
        addField(panel, 3, "Billing Tax", withSuffix(billingTaxField, "%"));
        addFiller(panel, 4);
        return panel;
    }

    private JPanel createNotificationsPanel() {
        JPanel panel = sectionPanel("Alerts");
        addField(panel, 0, "Notifications", notifyField);
        addField(panel, 1, "Appointments", appointmentReminderField);
        addField(panel, 2, "Pharmacy", lowStockAlertField);
        addField(panel, 3, "Telegram", telegramField);
        addField(panel, 4, "Bot Token", telegramTokenField);
        addField(panel, 5, "Chat ID", telegramChatField);
        addField(panel, 6, "", createTelegramActions());
        addFiller(panel, 7);
        return panel;
    }

    private JPanel createBackupPanel() {
        JPanel panel = sectionPanel("Backup");
        addField(panel, 0, "Reminder", autoBackupField);
        addField(panel, 1, "Frequency", backupFrequencyField);
        addField(panel, 2, "Destination", createBackupDestinationField());
        addField(panel, 3, "", createBackupActions());
        addFiller(panel, 4);
        return panel;
    }

    private JPanel createAppearancePanel() {
        JPanel panel = sectionPanel("Appearance");
        addField(panel, 0, "Theme", themeField);
        addField(panel, 1, "Preview", previewPanel);
        addFiller(panel, 2);

        previewPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        previewTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        ThemeManager.setRole(previewSubtitle, ThemeManager.ROLE_MUTED);
        JButton sampleButton = new JButton("Primary Action");
        ThemeManager.setRole(sampleButton, ThemeManager.ROLE_PRIMARY);
        JPanel previewText = new JPanel(new BorderLayout());
        previewText.setOpaque(false);
        previewText.add(previewTitle, BorderLayout.NORTH);
        previewText.add(previewSubtitle, BorderLayout.CENTER);
        previewPanel.add(previewText, BorderLayout.CENTER);
        previewPanel.add(sampleButton, BorderLayout.EAST);
        return panel;
    }

    private JPanel createActionBar() {
        JPanel actionBar = new JPanel(new BorderLayout());
        actionBar.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        actionBar.setOpaque(false);
        ThemeManager.setRole(statusLabel, ThemeManager.ROLE_MUTED);
        actionBar.add(statusLabel, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton reloadButton = new JButton("Reload");
        JButton defaultsButton = new JButton("Reset Defaults");
        JButton saveButton = new JButton("Save Settings");
        ThemeManager.setRole(saveButton, ThemeManager.ROLE_PRIMARY);
        ThemeManager.setRole(defaultsButton, ThemeManager.ROLE_DANGER);

        reloadButton.addActionListener(e -> {
            loadSettings();
            setStatus("Settings reloaded.");
        });
        defaultsButton.addActionListener(e -> resetDefaults());
        saveButton.addActionListener(e -> saveSettings());

        actions.add(reloadButton);
        actions.add(defaultsButton);
        actions.add(saveButton);
        actionBar.add(actions, BorderLayout.EAST);
        return actionBar;
    }

    private JPanel createTelegramActions() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        JButton testButton = new JButton("Send Test");
        showTokenField.addActionListener(e -> telegramTokenField.setEchoChar(showTokenField.isSelected() ? (char) 0 : '*'));
        testButton.addActionListener(e -> sendTelegramTest());
        panel.add(showTokenField);
        panel.add(testButton);
        return panel;
    }

    private JPanel createBackupDestinationField() {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setOpaque(false);
        JButton browseButton = new JButton("Browse");
        browseButton.addActionListener(e -> chooseBackupDestination());
        panel.add(backupDestinationField, BorderLayout.CENTER);
        panel.add(browseButton, BorderLayout.EAST);
        return panel;
    }

    private JPanel createBackupActions() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        JButton backupButton = new JButton("Backup Now");
        ThemeManager.setRole(backupButton, ThemeManager.ROLE_PRIMARY);
        backupButton.addActionListener(e -> createBackup());
        panel.add(backupButton);
        return panel;
    }

    private JPanel sectionPanel(String title) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY), title,
                        TitledBorder.LEFT, TitledBorder.TOP),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        ThemeManager.setRole(panel, ThemeManager.ROLE_SURFACE);
        return panel;
    }

    private void addField(JPanel panel, int row, String label, Component component) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.weightx = 0;
        labelConstraints.insets = new Insets(6, 0, 6, 16);
        labelConstraints.anchor = GridBagConstraints.WEST;

        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setHorizontalAlignment(SwingConstants.LEFT);
        panel.add(fieldLabel, labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(6, 0, 6, 0);
        panel.add(component, fieldConstraints);
    }

    private void addFiller(JPanel panel, int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.gridwidth = 2;
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.fill = GridBagConstraints.BOTH;
        panel.add(new JLabel(), constraints);
    }

    private JPanel withSuffix(Component component, String suffix) {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setOpaque(false);
        panel.add(component, BorderLayout.CENTER);
        JLabel suffixLabel = new JLabel(suffix);
        ThemeManager.setRole(suffixLabel, ThemeManager.ROLE_MUTED);
        panel.add(suffixLabel, BorderLayout.EAST);
        return panel;
    }

    private void loadSettings() {
        themeField.setSelectedItem(service.getSetting("app.theme", "light"));
        hospitalNameField.setText(service.getSetting("hospital.name", "Hospital Management System"));
        hospitalAddressField.setText(service.getSetting("hospital.address", ""));
        hospitalPhoneField.setText(service.getSetting("hospital.phone", ""));
        hospitalEmailField.setText(service.getSetting("hospital.email", ""));
        currencyField.setSelectedItem(service.getSetting("hospital.currency", "USD"));
        appointmentDurationField.setValue(parseInt("operations.defaultAppointmentMinutes", 30, 5, 240));
        lowStockThresholdField.setValue(parseInt("operations.lowStockThreshold", 10, 1, 10000));
        occupancyWarningField.setValue(parseInt("operations.wardOccupancyWarningPercent", 85, 1, 100));
        billingTaxField.setValue(parseDouble("billing.taxPercent", 0, 0, 100));
        notifyField.setSelected(parseBoolean("notifications.enabled", true));
        appointmentReminderField.setSelected(parseBoolean("notifications.appointmentReminders", true));
        lowStockAlertField.setSelected(parseBoolean("notifications.lowStockAlerts", true));
        telegramField.setSelected(parseBoolean("telegram.enabled", false));
        telegramTokenField.setText(service.getSetting("telegram.botToken", "8802488858:AAE9l74EUc5iwu6IDKdFry1hCt1R0VZiYXc"));
        telegramChatField.setText(service.getSetting("telegram.chatId", "7895117758"));
        showTokenField.setSelected(false);
        telegramTokenField.setEchoChar('*');
        autoBackupField.setSelected(parseBoolean("backup.autoEnabled", false));
        backupFrequencyField.setSelectedItem(service.getSetting("backup.frequency", "Daily"));
        backupDestinationField.setText(service.getSetting("backup.destination", "backups"));
    }

    private void saveSettings() {
        try {
            Map<String, String> settings = collectSettings();
            service.saveSettings(settings);
            service.applyTheme();
            applyTheme();
            setStatus("Settings saved at " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
            JOptionPane.showMessageDialog(this, "Settings saved successfully.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private Map<String, String> collectSettings() {
        String hospitalName = hospitalNameField.getText().trim();
        if (hospitalName.isEmpty()) {
            throw new IllegalArgumentException("Hospital name is required.");
        }
        String email = hospitalEmailField.getText().trim();
        if (!email.isEmpty() && !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Hospital email is not valid.");
        }

        Map<String, String> settings = new LinkedHashMap<>();
        settings.put("app.theme", String.valueOf(themeField.getSelectedItem()));
        settings.put("hospital.name", hospitalName);
        settings.put("hospital.address", hospitalAddressField.getText().trim());
        settings.put("hospital.phone", hospitalPhoneField.getText().trim());
        settings.put("hospital.email", email);
        settings.put("hospital.currency", String.valueOf(currencyField.getSelectedItem()));
        settings.put("operations.defaultAppointmentMinutes", String.valueOf(appointmentDurationField.getValue()));
        settings.put("operations.lowStockThreshold", String.valueOf(lowStockThresholdField.getValue()));
        settings.put("operations.wardOccupancyWarningPercent", String.valueOf(occupancyWarningField.getValue()));
        settings.put("billing.taxPercent", String.valueOf(billingTaxField.getValue()));
        settings.put("notifications.enabled", String.valueOf(notifyField.isSelected()));
        settings.put("notifications.appointmentReminders", String.valueOf(appointmentReminderField.isSelected()));
        settings.put("notifications.lowStockAlerts", String.valueOf(lowStockAlertField.isSelected()));
        settings.put("telegram.enabled", String.valueOf(telegramField.isSelected()));
        settings.put("telegram.botToken", new String(telegramTokenField.getPassword()).trim());
        settings.put("telegram.chatId", telegramChatField.getText().trim());
        settings.put("backup.autoEnabled", String.valueOf(autoBackupField.isSelected()));
        settings.put("backup.frequency", String.valueOf(backupFrequencyField.getSelectedItem()));
        settings.put("backup.destination", backupDestinationField.getText().trim().isEmpty()
                ? "backups"
                : backupDestinationField.getText().trim());
        return settings;
    }

    private void resetDefaults() {
        int result = JOptionPane.showConfirmDialog(this,
                "Reset settings to defaults?",
                "Confirm Reset",
                JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            service.resetDefaults();
            service.applyTheme();
            loadSettings();
            applyTheme();
            setStatus("Default settings restored.");
        }
    }

    private void chooseBackupDestination() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Select Backup Folder");
        String currentPath = backupDestinationField.getText().trim();
        if (!currentPath.isEmpty()) {
            chooser.setCurrentDirectory(new File(currentPath));
        }
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            backupDestinationField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void createBackup() {
        String destination = backupDestinationField.getText().trim();
        if (destination.isEmpty()) {
            destination = "backups";
        }
        boolean created = backupService.createDatabaseBackup(destination);
        if (created) {
            setStatus("Backup request completed.");
            JOptionPane.showMessageDialog(this, "Backup completed.");
        } else {
            JOptionPane.showMessageDialog(this, "Unable to create backup.", "Backup error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sendTelegramTest() {
        try {
            service.saveSettings(collectSettings());
            TelegramService.sendMessageAsync("HospitalMS test alert from Settings.");
            setStatus("Telegram test sent.");
            JOptionPane.showMessageDialog(this, "Telegram test queued.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private int parseInt(String key, int defaultValue, int min, int max) {
        try {
            int value = Integer.parseInt(service.getSetting(key, String.valueOf(defaultValue)));
            return Math.max(min, Math.min(max, value));
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private double parseDouble(String key, double defaultValue, double min, double max) {
        try {
            double value = Double.parseDouble(service.getSetting(key, String.valueOf(defaultValue)));
            return Math.max(min, Math.min(max, value));
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private boolean parseBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(service.getSetting(key, String.valueOf(defaultValue)));
    }

    private void setStatus(String text) {
        statusLabel.setText(text);
    }

    @Override
    public void applyTheme() {
        ThemeManager.Palette palette = ThemeManager.getPalette();
        if (rootPanel != null) {
            rootPanel.setBackground(palette.appBackground);
        }
        if (tabs != null) {
            tabs.setBackground(palette.surface);
            tabs.setForeground(palette.text);
        }
        previewPanel.setBackground(palette.surfaceAlt);
        previewPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(palette.border),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        previewTitle.setForeground(palette.text);
        previewSubtitle.setForeground(palette.mutedText);
        SwingUtilities.updateComponentTreeUI(this);
        for (Component child : getComponents()) {
            ThemeManager.applyToComponent(child);
        }
    }
}
