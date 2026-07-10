package hospitalms.audit;

public class AuditService {
    public void log(String action) {
        AuditLogger.record(action);
    }
}
