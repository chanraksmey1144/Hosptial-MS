package hospitalms.controller;

import hospitalms.model.User;
import hospitalms.service.AuthService;

public class AuthController {
    private final AuthService service = new AuthService();

    public User login(String username, String password) {
        return service.authenticate(username, password);
    }

    public boolean register(User user) {
        return service.register(user);
    }
}
