package hospitalms.service;

import hospitalms.model.Patient;
import hospitalms.repository.PatientRepository;
import java.util.List;
import java.util.Set;

public class PatientService {
    private final PatientRepository repository = new PatientRepository();
    private static final Set<String> GENDERS = Set.of("Male", "Female", "Other");
    private static final int MIN_AGE = 0;
    private static final int MAX_AGE = 150;

    public boolean registerPatient(Patient patient) {
        validatePatient(patient);
        boolean saved = repository.save(patient);
        if (saved) {
            TelegramService.sendMessageAsync(
                "🏥 Registered new patient" +
                "\n ID:                     " + patient.getId() +
                "\n Name:              " + patient.getName() +
                "\n Age:                  " + patient.getAge() +
                "\n Gender:           " + patient.getGender() +
                "\n Phone:             " + patient.getPhone() +
                "\n Address:          " + patient.getAddress()
            );
        }
        return saved;
    }
    public List<Patient> listPatients() {
        return repository.findAll();
    }
    public boolean updatePatient(Patient patient) {
        validatePatient(patient);
        boolean updated = repository.update(patient);
        if (updated) {
            TelegramService.sendMessageAsync(
                "✏️ Patient updated " +
                "\n ID:                     " + patient.getId() +
                "\n Name:              " + patient.getName() +
                "\n Age:                  " + patient.getAge() +
                "\n Gender:           " + patient.getGender() +
                "\n Phone:             " + patient.getPhone() +
                "\n Address:          " + patient.getAddress()
            );
        }
        return updated;
    }
    public boolean removePatient(int patientId) {
        if (patientId <= 0) {
            throw new IllegalArgumentException("Patient ID is required.");
        }
        boolean deleted = repository.delete(patientId);
        if (deleted) {
            TelegramService.sendMessageAsync(
                "🗑 Deleted patient record " +
                "\nID :                " + patientId 
            );
        }
        return deleted;
    }
    private void validatePatient(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient information is required.");
        }
        if (patient.getName() == null || patient.getName().isBlank()) {
            throw new IllegalArgumentException("Patient name is required.");
        }
        if (patient.getName().length() > 100) {
            throw new IllegalArgumentException("Patient name exceeds maximum length.");
        }
        patient.setName(patient.getName().trim());

        if (patient.getAge() < MIN_AGE || patient.getAge() > MAX_AGE) {
            throw new IllegalArgumentException("Patient age must be between " + MIN_AGE + " and " + MAX_AGE + ".");
        }
        if (patient.getGender() == null || patient.getGender().isBlank()) {
            patient.setGender("Other");
        } else {
            String gender = patient.getGender().trim();
            boolean validGender = GENDERS.stream()
                    .anyMatch(g -> g.equalsIgnoreCase(gender));
            if (!validGender) {
                throw new IllegalArgumentException("Gender must be Male, Female, or Other.");
            }
            patient.setGender(gender);
        }
        if (patient.getPhone() != null && !patient.getPhone().isBlank()) {
            String phone = patient.getPhone().trim();
            if (phone.length() < 6 || phone.length() > 20) {
                throw new IllegalArgumentException("Phone number length must be between 6 and 20 characters.");
            }
            patient.setPhone(phone);
        }
        if (patient.getAddress() != null && !patient.getAddress().isBlank()) {
            String address = patient.getAddress().trim();
            if (address.length() > 200) {
                throw new IllegalArgumentException("Address exceeds maximum length.");
            }
            patient.setAddress(address);
        }
    }
}
