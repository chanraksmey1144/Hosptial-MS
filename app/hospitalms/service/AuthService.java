package hospitalms.service;

import hospitalms.config.AppConfig;
import hospitalms.model.User;
import hospitalms.repository.UserRepository;

public class AuthService {
    private final UserRepository repository = new UserRepository();

    public User authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Username and password are required.");
        }

        try {
            User user = repository.findByCredentials(username, password);
            if (user != null) {
                return user;
            }
        } catch (Exception ex) {
            System.err.println("Authentication lookup warning: " + ex.getMessage());
        }

        if (matchesDefaultAdmin(username, password)) {
            return new User(
                    0,
                    AppConfig.DEFAULT_ADMIN_USERNAME,
                    AppConfig.DEFAULT_ADMIN_PASSWORD,
                    AppConfig.DEFAULT_ADMIN_FULLNAME,
                    AppConfig.DEFAULT_ADMIN_ROLE,
                    AppConfig.DEFAULT_ADMIN_EMAIL
            );
        }

        TelegramService.sendMessageAsync("⚠️ Failed login attempt for username : " + username);
        return null;
    }

    private boolean matchesDefaultAdmin(String username, String password) {
        return AppConfig.DEFAULT_ADMIN_USERNAME.equals(username)
                && AppConfig.DEFAULT_ADMIN_PASSWORD.equals(password);
    }
    public boolean register(User user) {
        if (repository.existsByUsername(user.getUsername())) {
            return false;
        }
        boolean saved = repository.save(user);
        if (saved) {
            TelegramService.sendMessageAsync(
                "👤 New account registered:    " + user.getUsername()+
                "\n Full Name :                " + user.getFullname() +
                "\n Role :                       " + user.getRole()
            );
        }
        return saved;
    }
}
