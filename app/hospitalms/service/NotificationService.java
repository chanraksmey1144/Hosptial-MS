package hospitalms.service;

public class NotificationService {
    public void notifyAdmin(String message) {
        TelegramService.sendMessageAsync(message);
    }
}
