package hospitalms.security;

import hospitalms.model.User;

public class SecurityManager {
    private static User currentUser;

    public static void login(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean hasRole(String... roles) {
        if (currentUser == null || currentUser.getRole() == null) {
            return false;
        }
        String currentRole = normalize(currentUser.getRole());
        for (String role : roles) {
            if (currentRole.equals(normalize(role))) {
                return true;
            }
        }
        return false;
    }

    public static boolean isAdmin() {
        return hasRole("ADMIN");
    }

    private static String normalize(String role) {
        return role == null ? "" : role.trim().toUpperCase();
    }
}
