package hospitalms.util;

public class Validator {
    public static boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }
}
