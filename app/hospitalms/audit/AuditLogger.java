package hospitalms.audit;

public class AuditLogger {
    public static void record(String message) {
        System.out.println("AUDIT: " + message);
    }
}
