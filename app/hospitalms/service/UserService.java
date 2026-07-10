package hospitalms.service;

import hospitalms.model.User;
import hospitalms.repository.UserRepository;
import hospitalms.security.PasswordEncoder;
import java.util.List;

public class UserService {
    private final UserRepository repository = new UserRepository();

    public boolean createUser(User user) {
        prepareUser(user);
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required.");
        }
        if (repository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists.");
        }
        user.setPassword(PasswordEncoder.encode(user.getPassword()));
        boolean saved = repository.save(user);
        if (saved) {
            TelegramService.sendMessageAsync(
                "👤 New user created: " + user.getUsername()+
                "\n Role: " + user.getRole()+
                "\n Email: " + user.getEmail()+
                "\n Full Name: " + user.getFullname()
            );
        }
        return saved;
    }

    public List<User> listUsers() {
        return repository.findAll();
    }

    public boolean updateUser(User user) {
        prepareUser(user);
        if (user.getPassword() != null && PasswordEncoder.needsEncoding(user.getPassword())) {
            user.setPassword(PasswordEncoder.encode(user.getPassword()));
        }
        boolean updated = repository.update(user);
        if (updated) {
            TelegramService.sendMessageAsync(
                "✏️ User updated: " + user.getUsername()+
                "\n Role: " + user.getRole()+
                "\n Email : " + user.getEmail()+
                "\n Full Name: " + user.getFullname()
            );
        }
        return updated;
    }

    public boolean deleteUser(int userId) {
        boolean deleted = repository.delete(userId);
        if (deleted) {
            TelegramService.sendMessageAsync("🗑 User deleted: " + userId);
        }
        return deleted;
    }

    private void prepareUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User information is required.");
        }
        if (user.getUsername() != null) {
            user.setUsername(user.getUsername().trim());
        }
        if (user.getFullname() != null) {
            user.setFullname(user.getFullname().trim());
        }
        if (user.getEmail() != null) {
            user.setEmail(user.getEmail().trim());
        }
        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("RECEPTIONIST");
        } else {
            user.setRole(user.getRole().trim().toUpperCase());
        }
    }
}
