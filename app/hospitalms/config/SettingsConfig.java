package hospitalms.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.Set;

public class SettingsConfig {
    private static final String SETTINGS_FILE = resolveSettingsFile();
    private final Properties properties = new Properties();

    public SettingsConfig() {
        load();
    }

    public void load() {
        try (FileInputStream stream = new FileInputStream(SETTINGS_FILE)) {
            properties.load(stream);
            boolean changed = ensureDefaultSettings();
            changed |= removeSecretSettings();
            if (changed) {
                save();
            }
        } catch (IOException ex) {
            ensureSettingsDirectory();
            setDefaultSettings();
            save();
        }
    }

    public String get(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public void set(String key, String value) {
        if (isSecretSetting(key)) {
            return;
        }
        properties.setProperty(key, value);
    }

    public void resetDefaults() {
        properties.clear();
        setDefaultSettings();
        save();
    }

    public Set<String> keys() {
        return properties.stringPropertyNames();
    }

    public void save() {
        ensureSettingsDirectory();
        try (FileOutputStream stream = new FileOutputStream(SETTINGS_FILE)) {
            properties.store(stream, "Hospital Management System Settings");
        } catch (IOException ex) {
            System.err.println("SettingsConfig.save error: " + ex.getMessage());
        }
    }

    private void setDefaultSettings() {
        properties.setProperty("app.theme", "light");
        properties.setProperty("hospital.name", "Hospital Management System");
        properties.setProperty("hospital.address", "");
        properties.setProperty("hospital.phone", "");
        properties.setProperty("hospital.email", "");
        properties.setProperty("hospital.currency", "USD");
        properties.setProperty("operations.defaultAppointmentMinutes", "30");
        properties.setProperty("operations.lowStockThreshold", "10");
        properties.setProperty("operations.wardOccupancyWarningPercent", "85");
        properties.setProperty("billing.taxPercent", "0");
        properties.setProperty("backup.destination", "backups");
        properties.setProperty("backup.autoEnabled", "false");
        properties.setProperty("backup.frequency", "Daily");
        properties.setProperty("notifications.enabled", "true");
        properties.setProperty("notifications.appointmentReminders", "true");
        properties.setProperty("notifications.lowStockAlerts", "true");
        properties.setProperty("telegram.enabled", "true");
    }

    private boolean ensureDefaultSettings() {
        Properties defaults = new Properties();
        defaults.setProperty("app.theme", "light");
        defaults.setProperty("hospital.name", "Hospital Management System");
        defaults.setProperty("hospital.address", "");
        defaults.setProperty("hospital.phone", "");
        defaults.setProperty("hospital.email", "");
        defaults.setProperty("hospital.currency", "USD");
        defaults.setProperty("operations.defaultAppointmentMinutes", "30");
        defaults.setProperty("operations.lowStockThreshold", "10");
        defaults.setProperty("operations.wardOccupancyWarningPercent", "85");
        defaults.setProperty("billing.taxPercent", "0");
        defaults.setProperty("backup.destination", "backups");
        defaults.setProperty("backup.autoEnabled", "false");
        defaults.setProperty("backup.frequency", "Daily");
        defaults.setProperty("notifications.enabled", "true");
        defaults.setProperty("notifications.appointmentReminders", "true");
        defaults.setProperty("notifications.lowStockAlerts", "true");
        defaults.setProperty("telegram.enabled", "true");

        boolean changed = false;
        for (String key : defaults.stringPropertyNames()) {
            if (!properties.containsKey(key)) {
                properties.setProperty(key, defaults.getProperty(key));
                changed = true;
            }
        }
        return changed;
    }

    private boolean removeSecretSettings() {
        boolean removed = false;
        removed |= properties.remove("telegram.botToken") != null;
        removed |= properties.remove("telegram.chatId") != null;
        return removed;
    }

    private boolean isSecretSetting(String key) {
        return "telegram.botToken".equals(key) || "telegram.chatId".equals(key);
    }

    private void ensureSettingsDirectory() {
        File file = new File(SETTINGS_FILE);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }

    private static String resolveSettingsFile() {
        String override = System.getProperty("hospitalms.settings.file");
        if (override != null && !override.isBlank()) {
            return override;
        }

        File candidate = new File(System.getProperty("user.dir"), "app/hospitalms/resources/settings.properties");
        if (candidate.exists()) {
            return candidate.getPath();
        }
        return "app/hospitalms/resources/settings.properties";
    }
}
