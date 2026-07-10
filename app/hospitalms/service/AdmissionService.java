package hospitalms.service;

import hospitalms.domain.Admission;
import hospitalms.domain.WardOccupancy;
import hospitalms.repository.AdmissionRepository;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;

public class AdmissionService {
    private static final Set<String> STATUSES = Set.of("Admitted", "Discharged", "Transferred");
    private final AdmissionRepository repository = new AdmissionRepository();

    public boolean admitPatient(Admission admission) {
        validateAdmission(admission, 0);
        boolean created = repository.save(admission);
        if (created) {
            TelegramService.sendMessageAsync(
                    "Patient admitted"
                    + "\nAdmission ID: " + admission.getId()
                    + "\nStatus: " + admission.getStatus()
                    + "\nDate: " + admission.getAdmissionDate()
                    + "\nPatient ID: " + admission.getPatientId()
                    + "\nWard ID: " + admission.getWardId()
                    + "\nBed: " + admission.getBedNumber()
                    + "\nDate: " + admission.getAdmissionDate());
        }
        return created;
    }

    public List<Admission> listAdmissions() {
        return repository.findAll();
    }

    public List<WardOccupancy> listWardOccupancy() {
        return repository.findWardOccupancy();
    }

    public boolean updateAdmission(Admission admission) {
        if (admission.getId() <= 0) {
            throw new IllegalArgumentException("Admission ID is required.");
        }
        validateAdmission(admission, admission.getId());
        boolean updated = repository.update(admission);
        if (updated) {
            TelegramService.sendMessageAsync(
                    "Admission updated"
                    + "\nAdmission ID: " + admission.getId()
                    + "\nStatus: " + admission.getStatus()
                    + "\nDate: " + admission.getAdmissionDate()
                    + "\nPatient ID: " + admission.getPatientId()
                    + "\nWard ID: " + admission.getWardId()
                    + "\nBed: " + admission.getBedNumber()
                );
        }
        return updated;
    }

    public boolean dischargeAdmission(int admissionId, String dischargeDate) {
        if (admissionId <= 0) {
            throw new IllegalArgumentException("Admission ID is required.");
        }
        String normalizedDate = dischargeDate == null || dischargeDate.isBlank()
                ? LocalDate.now().toString()
                : requireDate(dischargeDate, "Discharge date");
        boolean discharged = repository.discharge(admissionId, normalizedDate);
        if (discharged) {
            TelegramService.sendMessageAsync(
                    "Patient discharged"
                    + "\nAdmission ID: " + admissionId
                    + "\nDate: " + normalizedDate
                );
        }
        return discharged;
    }

    public boolean removeAdmission(int admissionId) {
        if (admissionId <= 0) {
            throw new IllegalArgumentException("Admission ID is required.");
        }
        return repository.delete(admissionId);
    }

    private void validateAdmission(Admission admission, int excludingAdmissionId) {
        if (admission == null) {
            throw new IllegalArgumentException("Admission information is required.");
        }
        if (admission.getPatientId() <= 0) {
            throw new IllegalArgumentException("Patient selection is required.");
        }
        if (admission.getWardId() <= 0) {
            throw new IllegalArgumentException("Ward selection is required.");
        }
        if (admission.getBedNumber() <= 0) {
            throw new IllegalArgumentException("Bed number must be greater than zero.");
        }

        admission.setAdmissionDate(requireDate(admission.getAdmissionDate(), "Admission date"));
        admission.setDischargeDate(optionalDate(admission.getDischargeDate(), "Discharge date"));
        admission.setDiagnosis(trimToNull(admission.getDiagnosis()));
        admission.setStatus(normalizeStatus(admission.getStatus()));

        if ("Admitted".equals(admission.getStatus()) && admission.getDischargeDate() != null) {
            throw new IllegalArgumentException("Active admissions cannot have a discharge date.");
        }
        if (!"Admitted".equals(admission.getStatus()) && admission.getDischargeDate() == null) {
            admission.setDischargeDate(LocalDate.now().toString());
        }

        int capacity = repository.findWardCapacity(admission.getWardId());
        if (capacity < 0) {
            throw new IllegalArgumentException("Selected ward was not found.");
        }
        if (admission.getBedNumber() > capacity) {
            throw new IllegalArgumentException("Bed number cannot be greater than ward capacity.");
        }

        if ("Admitted".equals(admission.getStatus())) {
            if (repository.hasActiveAdmissionForPatient(admission.getPatientId(), excludingAdmissionId)) {
                throw new IllegalArgumentException("Patient already has an active admission.");
            }
            if (repository.isBedOccupied(admission.getWardId(), admission.getBedNumber(), excludingAdmissionId)) {
                throw new IllegalArgumentException("Selected bed is already occupied.");
            }
            if (repository.countActiveAdmissionsForWard(admission.getWardId(), excludingAdmissionId) >= capacity) {
                throw new IllegalArgumentException("Selected ward has no available beds.");
            }
        }
    }

    private String requireDate(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        try {
            return LocalDate.parse(value.trim()).toString();
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(label + " must use yyyy-MM-dd.");
        }
    }

    private String optionalDate(String value, String label) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return requireDate(value, label);
    }

    private String normalizeStatus(String status) {
        String selected = status == null || status.isBlank() ? "Admitted" : status.trim();
        for (String allowed : STATUSES) {
            if (allowed.equalsIgnoreCase(selected)) {
                return allowed;
            }
        }
        throw new IllegalArgumentException("Admission status must be Admitted, Discharged, or Transferred.");
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
