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
    public static final String DB_HOST = "localhost";
    public static final String DB_PORT = "3307";
    public static final String DB_NAME = "db_hospital";
    public static final String DB_USER = "root";
    public static final String DB_PASSWORD = "";
    public static final String DB_URL =
            "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    public static final String BOT_TOKEN = "8802488858:AAE9l74EUc5iwu6IDKdFry1hCt1R0VZiYXc";
    public static final String CHAT_ID = "7895117758";
    // Returns a new database connection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
