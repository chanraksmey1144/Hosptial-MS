package hospitalms.controller;

import hospitalms.service.AuthService;

public class LoginController {
    private final AuthService service = new AuthService();

    public boolean authenticate(String username, String password) {
        return service.authenticate(username, password) != null;
    }
}
