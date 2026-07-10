package hospitalms.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public final class TelegramRecordNotifier {
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private TelegramRecordNotifier() {
    }

    public static Map<String, Object> fields(Object... values) {
        Map<String, Object> fields = new LinkedHashMap<>();
        for (int index = 0; index + 1 < values.length; index += 2) {
            fields.put(String.valueOf(values[index]), values[index + 1]);
        }
        return fields;
    }

    public static void sendCreated(String recordType, Map<String, Object> fields) {
        sendRecordEvent("Created", recordType, fields);
    }

    public static void sendUpdated(String recordType, Map<String, Object> fields) {
        sendRecordEvent("Updated", recordType, fields);
    }

    public static void sendDeleted(String recordType, Map<String, Object> fields) {
        sendRecordEvent("Deleted", recordType, fields);
    }

    public static void sendEvent(String action, String recordType, Map<String, Object> fields) {
        sendRecordEvent(action, recordType, fields);
    }

    public static void sendSystemEvent(String title, Map<String, Object> fields) {
        sendRecordEvent("System Event", title, fields);
    }

    private static void sendRecordEvent(String action, String recordType, Map<String, Object> fields) {
        StringBuilder message = new StringBuilder();
        message.append("<b>HospitalMS ").append(escape(action)).append("</b>");
        message.append("\nRecord: ").append(escape(recordType));
        message.append("\nTime: ").append(LocalDateTime.now().format(TIMESTAMP_FORMAT));
        if (fields != null && !fields.isEmpty()) {
            message.append("\n\n");
            for (Map.Entry<String, Object> entry : fields.entrySet()) {
                message.append("<b>")
                        .append(escape(entry.getKey()))
                        .append(":</b> ")
                        .append(escape(formatValue(entry.getValue())))
                        .append('\n');
            }
        }
        TelegramService.sendMessageAsync(message.toString().trim());
    }

    private static String formatValue(Object value) {
        if (value == null) {
            return "";
        }
        String text = String.valueOf(value);
        if (text.isBlank()) {
            return "";
        }
        return text;
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
