package hospitalms.config;

public class SecurityConfig {
    public static final String JWT_SECRET = "replace-with-strong-secret";
    public static final int PASSWORD_MIN_LENGTH = 8;
    public static final String[] DEFAULT_ROLES = {"ADMIN", "DOCTOR", "NURSE", "RECEPTIONIST"};
}
