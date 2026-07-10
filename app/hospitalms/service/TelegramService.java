package hospitalms.service;

import hospitalms.config.Config;
import hospitalms.config.SettingsConfig;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class TelegramService {
    private static final int MAX_LEN = 4000;
    private static final int MAX_RETRIES = 3;
    private static final long BACKOFF_MS = 1000L;

    public static void sendMessage(String message) {
        if (message == null || message.isBlank()) return;

        SettingsConfig settings = new SettingsConfig();
        if (!isEnabled(settings)) {
            System.out.println("TelegramService: notifications disabled in settings. Skipping send.");
            return;
        }

        String botToken = Config.BOT_TOKEN;
        String chatId = Config.CHAT_ID;
        if (botToken == null || botToken.isBlank() || chatId == null || chatId.isBlank()) {
            System.out.println("TelegramService: BOT_TOKEN or CHAT_ID missing in settings. Skipping send.");
            return;
        }

        sendParts(message, botToken, chatId);
    }

    public static void sendMessageAsync(String message) {
        if (message == null || message.isBlank()) return;

        SettingsConfig settings = new SettingsConfig();
        if (!isEnabled(settings)) {
            System.out.println("TelegramService: notifications disabled in settings. Skipping send.");
            return;
        }

        String botToken = Config.BOT_TOKEN;
        String chatId = Config.CHAT_ID;
        if (botToken == null || botToken.isBlank() || chatId == null || chatId.isBlank()) {
            System.out.println("TelegramService: BOT_TOKEN or CHAT_ID missing in settings. Skipping send.");
            return;
        }

        executor.submit(() -> sendParts(message, botToken, chatId));
    }

    private static boolean isEnabled(SettingsConfig settings) {
        boolean notificationsEnabled = Boolean.parseBoolean(settings.get("notifications.enabled", "true"));
        boolean telegramEnabled = Boolean.parseBoolean(settings.get("telegram.enabled", "true"));
        return notificationsEnabled && telegramEnabled;
    }

    private static void sendParts(String message, String botToken, String chatId) {
        List<String> parts = splitMessage(message);
        for (String part : parts) {
            boolean sent = false;
            int attempts = 0;
            while (!sent && attempts < MAX_RETRIES) {
                attempts++;
                try {
                    sent = sendOnce(part, botToken, chatId);
                    if (!sent) {
                        Thread.sleep(BACKOFF_MS * attempts);
                    }
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception ex) {
                    System.out.println("Telegram send attempt failed: " + ex.getMessage());
                    try {
                        Thread.sleep(BACKOFF_MS * attempts);
                    } catch (InterruptedException ignore) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
            if (!sent) {
                System.out.println("TelegramService: failed to send message part after " + attempts + " attempts.");
            }
        }
    }

    private static List<String> splitMessage(String message) {
        List<String> parts = new ArrayList<>();
        if (message.length() <= MAX_LEN) {
            parts.add(message);
            return parts;
        }

        String[] lines = message.split("\n");
        StringBuilder current = new StringBuilder();
        for (String line : lines) {
            if (current.length() + line.length() + 1 > MAX_LEN) {
                parts.add(current.toString());
                current = new StringBuilder();
            }
            if (current.length() > 0) {
                current.append('\n');
            }
            current.append(line);
        }
        if (current.length() > 0) {
            parts.add(current.toString());
        }
        return parts;
    }

    private static boolean sendOnce(String messagePart, String botToken, String chatId) {
        try {
            String apiURL = "https://api.telegram.org/bot" + botToken + "/sendMessage";
            String urlParameters = "chat_id=" + chatId + "&text=" + URLEncoder.encode(messagePart, StandardCharsets.UTF_8) + "&parse_mode=HTML";
            URL url = new URL(apiURL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            try (OutputStream os = conn.getOutputStream()) {
                os.write(urlParameters.getBytes(StandardCharsets.UTF_8));
                os.flush();
            }
            int responseCode = conn.getResponseCode();
            try (InputStream is = (responseCode >= 200 && responseCode < 300) ? conn.getInputStream() : conn.getErrorStream()) {
                if (is == null) {
                    System.out.println("Telegram send failed: empty response stream.");
                    return false;
                }
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buffer = new byte[1024];
                int len;
                while ((len = is.read(buffer)) != -1) {
                    baos.write(buffer, 0, len);
                }
                String resp = new String(baos.toByteArray(), StandardCharsets.UTF_8);
                if (responseCode >= 200 && responseCode < 300) {
                    System.out.println("Telegram message sent. Response: " + resp);
                    return true;
                }
                System.out.println("Telegram send failed (code=" + responseCode + "): " + resp);
                return false;
            }
        } catch (Exception e) {
            System.out.println("Telegram send exception: " + e.getMessage());
            return false;
        }
    }

    private static final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "telegram-sender");
        t.setDaemon(true);
        return t;
    });

    public static void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(3, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) {
        String msg = (args != null && args.length > 0) ? String.join(" ", args) : "Test message from HospitalMS";
        sendMessage(msg);
    }
}
