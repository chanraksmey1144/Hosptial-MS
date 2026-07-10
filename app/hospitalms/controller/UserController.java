package hospitalms.controller;

import hospitalms.model.User;
import hospitalms.service.UserService;
import java.util.List;

public class UserController {
    private final UserService service = new UserService();

    public boolean createUser(User user) {
        return service.createUser(user);
    }

    public List<User> getUsers() {
        return service.listUsers();
    }

    public boolean updateUser(User user) {
        return service.updateUser(user);
    }

    public boolean deleteUser(int userId) {
        return service.deleteUser(userId);
    }
}
