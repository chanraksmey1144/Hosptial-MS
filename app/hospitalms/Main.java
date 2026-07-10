package hospitalms;

import hospitalms.bootstrap.ApplicationStarter;
import hospitalms.service.TelegramService;

public class Main {
    public static void main(String[] args) {
        System.out.println("=================================");
        System.out.println(" HOSPITAL MANAGEMENT SYSTEM");
        System.out.println("=================================");
        ApplicationStarter.start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down background services...");
            TelegramService.shutdown();
        }));
        System.out.println("System Ready!");
    }
}
