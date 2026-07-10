package hospitalms.service;

import hospitalms.config.SettingsConfig;
import hospitalms.ui.theme.ThemeManager;
import java.util.LinkedHashMap;
import java.util.Map;

public class SettingsService {
    private final SettingsConfig config = new SettingsConfig();

    public String getSetting(String key, String defaultValue) {
        return config.get(key, defaultValue);
    }

    public void setSetting(String key, String value) {
        config.set(key, value);
        config.save();
    }

    public void saveSettings(Map<String, String> settings) {
        for (Map.Entry<String, String> entry : settings.entrySet()) {
            config.set(entry.getKey(), entry.getValue());
        }
        config.save();
    }

    public Map<String, String> getAllSettings() {
        Map<String, String> settings = new LinkedHashMap<>();
        for (String key : config.keys()) {
            settings.put(key, config.get(key, ""));
        }
        return settings;
    }

    public void resetDefaults() {
        config.resetDefaults();
    }

    public void applyTheme() {
        String theme = getSetting("app.theme", "light");
        ThemeManager.setTheme(theme);
        ThemeManager.applyToOpenWindows();
    }
}
