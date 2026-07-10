package hospitalms.bootstrap;

import hospitalms.service.SettingsService;
import hospitalms.ui.auth.LoginForm;
import javax.swing.SwingUtilities;

public class ApplicationStarter {
    public static void start() {
        SystemInitializer.initialize();

        SettingsService settingsService = new SettingsService();
        settingsService.applyTheme();

        SwingUtilities.invokeLater(() -> {
            LoginForm loginForm = new LoginForm();
            loginForm.setLocationRelativeTo(null);
            loginForm.setVisible(true);
        });
    }
}
