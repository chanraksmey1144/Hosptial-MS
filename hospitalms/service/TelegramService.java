package hospitalms.service;

import hospitalms.config.Config;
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
    // Main method to send message
    public static void sendMessage(String message) {
        // split long messages to meet Telegram's 4096 char limit (use safe 4000)
        final int MAX_LEN = 4000;
        if (message == null || message.isEmpty()) return;
        List<String> parts = new ArrayList<>();
        if (message.length() <= MAX_LEN) {
            parts.add(message);
        } else {
            // try to split on newlines for readability
            String[] lines = message.split("\n");
            StringBuilder cur = new StringBuilder();
            for (String ln : lines) {
                if (cur.length() + ln.length() + 1 > MAX_LEN) {
                    parts.add(cur.toString());
                    cur = new StringBuilder();
                }
                if (cur.length() > 0) cur.append('\n');
                cur.append(ln);
            }
            if (cur.length() > 0) parts.add(cur.toString());
        }
        for (String part : parts) {
            // send each part with retry/backoff
            boolean sent = false;
            int attempts = 0;
            final int MAX_RETRIES = 3;
            final long BACKOFF_MS = 1000L;
            while (!sent && attempts < MAX_RETRIES) {
                attempts++;
                try {
                    sent = sendOnce(part);
                    if (!sent) {
                        Thread.sleep(BACKOFF_MS * attempts);
                    }
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception ex) {
                    System.out.println("Telegram send attempt failed: " + ex.getMessage());
                    try { Thread.sleep(BACKOFF_MS * attempts); } catch (InterruptedException ignore) { Thread.currentThread().interrupt(); break; }
                }
            }
            if (!sent) {
                System.out.println("TelegramService: failed to send message part after " + attempts + " attempts.");
            }
        }
    }
    private static boolean sendOnce(String messagePart) {
        try {
            String botToken = Config.BOT_TOKEN;
            String chatId = Config.CHAT_ID;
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
            InputStream is = (responseCode >= 200 && responseCode < 300) ? conn.getInputStream() : conn.getErrorStream();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int len;
            while ((len = is.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
            String resp = new String(baos.toByteArray(), StandardCharsets.UTF_8);
            is.close();
            if (responseCode >= 200 && responseCode < 300) {
                System.out.println("Telegram message sent. Response: " + resp);
                return true;
            } else {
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
    public static void sendMessageAsync(String message) {
        if (message == null || message.isEmpty()) return;
        // validate config quickly
        if (Config.BOT_TOKEN == null || Config.BOT_TOKEN.isBlank() || Config.CHAT_ID == null || Config.CHAT_ID.isBlank()) {
            System.out.println("TelegramService: BOT_TOKEN or CHAT_ID not configured. Skipping send.");
            return;
        }
        executor.submit(() -> sendMessage(message));
    }
    // Optional: shutdown executor gracefully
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
    // For quick testing from command line
    public static void main(String[] args) {
        String msg = (args != null && args.length > 0) ? String.join(" ", args) : "Test message from HospitalMS";
        sendMessage(msg);
    }
}