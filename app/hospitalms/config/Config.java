package hospitalms.config;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Config {
    public static void main(String[] args) {
    System.out.println("Testing Database Connection...");
    try (Connection conn = getConnection()) {
        if (conn != null && !conn.isClosed()) {
            System.out.println("Database Connected Successfully!");
        }
    } catch (SQLException e) {
        System.out.println("Connection Failed!");
        e.printStackTrace();
    }
}
    public static final String APP_NAME = "Hospital Management System";
    public static final String VERSION = "1.0";
    // Database
    public static final String DB_HOST = configValue("hospitalms.db.host", "HOSPITALMS_DB_HOST", "localhost");
    public static final String DB_PORT = configValue("hospitalms.db.port", "HOSPITALMS_DB_PORT", "3307");
    public static final String DB_NAME = configValue("hospitalms.db.name", "HOSPITALMS_DB_NAME", "db_hospital");
    public static final String DB_USER = configValue("hospitalms.db.user", "HOSPITALMS_DB_USER", "root");
    public static final String DB_PASSWORD = configValue("hospitalms.db.password", "HOSPITALMS_DB_PASSWORD", "");
    public static final String DB_URL =
            "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME
            + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    public static final String BOT_TOKEN = configValue("hospitalms.telegram.botToken", "HOSPITALMS_TELEGRAM_BOT_TOKEN", "");
    public static final String CHAT_ID = configValue("hospitalms.telegram.chatId", "HOSPITALMS_TELEGRAM_CHAT_ID", "");
    // Returns a new database connection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private static String configValue(String propertyName, String environmentName, String defaultValue) {
        String propertyValue = System.getProperty(propertyName);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
        }
        String environmentValue = System.getenv(environmentName);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }
        return defaultValue;
    }
}
