package hospitalms.service;

import hospitalms.model.Billing;
import hospitalms.repository.BillingRepository;
import hospitalms.repository.DoctorRepository;
import hospitalms.repository.PatientRepository;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;

public class BillingService {
    private final BillingRepository repository = new BillingRepository();
    private final PatientRepository patientRepository = new PatientRepository();
    private final DoctorRepository doctorRepository = new DoctorRepository();
    private static final Set<String> STATUSES = Set.of("Unpaid", "Partially Paid", "Paid", "Cancelled");
    private static final Set<String> ALLOWED_SERVICES = Set.of(
        "Consultation", "Surgery", "Lab Tests", "Medication", 
        "Hospitalization", "Treatment", "Checkup", "Other"
    );
    public boolean generateBilling(Billing billing) {
        validateBilling(billing);
        boolean created = repository.save(billing);
        if (created) {
            TelegramService.sendMessageAsync(
                "💰 Billing record created " +
                "\n ID :                      " + billing.getId() + 
                "\n Patient ID :       " + billing.getPatientId() +
                "\n Patient :          " + billing.getPatientName() +
                "\n Doctor :            " + billing.getDoctorName() +
                "\n Service :            " + billing.getService() +
                "\n Amount :          $" + String.format("%.2f", billing.getAmount()) +
                "\n Date :                 " + billing.getDate() +
                "\n Status :              " + billing.getStatus()
            );
        }
        return created;
    }
    public List<Billing> listBillings() {
        return repository.findAll();
    }
    public boolean updateBilling(Billing billing) {
        validateBilling(billing);
        boolean updated = repository.update(billing);
        if (updated) {
            TelegramService.sendMessageAsync(
                "✏️ Billing updated: " +
                "\n ID :                      " + billing.getId() + 
                "\n Patient ID :       " + billing.getPatientId() +
                "\n Service :            " + billing.getService() +
                "\n Amount :          $" + String.format("%.2f", billing.getAmount()) +
                "\n Date :                 " + billing.getDate() +
                "\n Status :              " + billing.getStatus()
            );
        }
        return updated;
    }
    public boolean removeBilling(int billingId) {
        boolean removed = repository.delete(billingId);
        if (removed) {
            TelegramService.sendMessageAsync(
                "🗑 Billing deleted: " +
                "\n ID :           " + billingId 
            );
        }
        return removed;
    }
    public Billing getBillingById(int billingId) {
        List<Billing> billings = repository.findAll();
        return billings.stream()
                .filter(b -> b.getId() == billingId)
                .findFirst()
                .orElse(null);
    }
    private void validateBilling(Billing billing) {
        if (billing == null) {
            throw new IllegalArgumentException("Billing information is required.");
        }
        if (billing.getPatientId() <= 0) {
            throw new IllegalArgumentException("Patient selection is required.");
        }
        boolean patientExists = patientRepository.findAll().stream()
                .anyMatch(p -> p.getId() == billing.getPatientId());
        if (!patientExists) {
            throw new IllegalArgumentException("Patient not found. Please select a valid patient.");
        }
        if (billing.getDoctorId() <= 0) {
            throw new IllegalArgumentException("Doctor selection is required.");
        }
        boolean doctorExists = doctorRepository.findAll().stream()
                .anyMatch(d -> d.getId() == billing.getDoctorId());
        if (!doctorExists) {
            throw new IllegalArgumentException("Doctor not found. Please select a valid doctor.");
        }
        if (billing.getService() == null || billing.getService().isBlank()) {
            throw new IllegalArgumentException("Billing service is required.");
        }
        billing.setService(billing.getService().trim());

        if (billing.getAmount() <= 0) {
            throw new IllegalArgumentException("Billing amount must be positive.");
        }
        if (billing.getAmount() > 999999.99) {
            throw new IllegalArgumentException("Billing amount exceeds maximum limit.");
        }
        billing.setDate(requireDate(billing.getDate()));
        
        billing.setStatus(normalizeStatus(billing.getStatus()));
    }
    private String requireDate(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Billing date is required.");
        }
        try {
            LocalDate date = LocalDate.parse(value.trim());
            if (date.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("Billing date cannot be in the future.");
            }
            return date.toString();
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Billing date must use yyyy-MM-dd format.");
        }
    }
    private String normalizeStatus(String status) {
        String selected = status == null || status.isBlank() ? "Unpaid" : status.trim();
        for (String allowed : STATUSES) {
            if (allowed.equalsIgnoreCase(selected)) {
                return allowed;
            }
        }
        throw new IllegalArgumentException("Billing status must be Unpaid, Partially Paid, Paid, or Cancelled.");
    }
}
