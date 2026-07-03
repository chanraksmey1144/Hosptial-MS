package hospitalms;

import hospitalms.config.DBConnection;
import hospitalms.service.TelegramService;
import hospitalms.view.LoginForm;
import java.sql.Connection;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        System.out.println("=================================");
        System.out.println(" HOSPITAL MANAGEMENT SYSTEM");
        System.out.println("=================================");

        // Test Database Connection
        try (Connection conn = DBConnection.getConnection()) {

            if (conn != null && !conn.isClosed()) {
                System.out.println("Database Connected Successfully!");
            }

        } catch (Exception e) {

            System.out.println("Database Connection Failed!");
            e.printStackTrace();
            return;
        }

        System.out.println("Starting Application...");

        // Open Login Form
        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });

        // Ensure Telegram sender is shutdown on JVM exit so queued messages are flushed
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down background services...");
            TelegramService.shutdown();
        }));

        System.out.println("System Ready!");
    }
}