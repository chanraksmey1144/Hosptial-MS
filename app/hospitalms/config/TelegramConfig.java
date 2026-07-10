package hospitalms.config;

public class TelegramConfig {
    public static final String BOT_TOKEN = Config.BOT_TOKEN;
    public static final String CHAT_ID = Config.CHAT_ID;
    public static final boolean ENABLED = BOT_TOKEN != null && !BOT_TOKEN.isBlank() && CHAT_ID != null && !CHAT_ID.isBlank();
}
