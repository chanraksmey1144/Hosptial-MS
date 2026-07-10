package hospitalms.bootstrap;

import hospitalms.service.UserService;
import hospitalms.model.User;
import hospitalms.config.AppConfig;

public class DatabaseSeeder {
    public static void seed() {
        User admin = new User(
                AppConfig.DEFAULT_ADMIN_USERNAME,
                AppConfig.DEFAULT_ADMIN_PASSWORD,
                AppConfig.DEFAULT_ADMIN_FULLNAME,
                AppConfig.DEFAULT_ADMIN_ROLE,
                AppConfig.DEFAULT_ADMIN_EMAIL
        );
        try {
            new UserService().createUser(admin);
        } catch (Exception e) {
            System.err.println("Default admin already exists or seed failure: " + e.getMessage());
        }
    }
}
