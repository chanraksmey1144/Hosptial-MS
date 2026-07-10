package hospitalms.service;

import hospitalms.model.Doctor;
import hospitalms.repository.DoctorRepository;
import java.util.List;
import java.util.Set;

public class DoctorService {
    private final DoctorRepository repository = new DoctorRepository();
    private static final Set<String> GENDERS = Set.of("Male", "Female", "Other");

    public boolean addDoctor(Doctor doctor) {
        validateDoctor(doctor);
        boolean created = repository.save(doctor);
        if (created) {
            TelegramService.sendMessageAsync(
                "🩺 New doctor added " +
                "\n ID :                           " + doctor.getId() + 
                "\n Name :                   " + doctor.getName() +
                "\n Gender :               " + doctor.getGender() +
                "\n Specialization :    " + doctor.getSpecialization() +
                "\n Phone :                  " + doctor.getPhone()
            );
        }
        return created;
    }
    public List<Doctor> getDoctors() {
        return repository.findAll();
    }
    public boolean updateDoctor(Doctor doctor) {
        validateDoctor(doctor);
        boolean updated = repository.update(doctor);
        if (updated) {
            TelegramService.sendMessageAsync(
                "✏️ Doctor updated " +
                "\n ID :                          " + doctor.getId() + 
                "\n Name :                   " + doctor.getName() +
                "\n Gender :                " + doctor.getGender() +
                "\n Specialization :    " + doctor.getSpecialization() +
                "\n Phone :                  " + doctor.getPhone()
            );
        }
        return updated;
    }
    public boolean deleteDoctor(int doctorId) {
        if (doctorId <= 0) {
            throw new IllegalArgumentException("Doctor ID is required.");
        }
        boolean deleted = repository.delete(doctorId);
        if (deleted) {
            TelegramService.sendMessageAsync(
                "🗑 Doctor deleted " +
                "\n ID :                          " + doctorId 
            );
        }
        return deleted;
    }
    private void validateDoctor(Doctor doctor) {
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor information is required.");
        }
        if (doctor.getName() == null || doctor.getName().isBlank()) {
            throw new IllegalArgumentException("Doctor name is required.");
        }
        if (doctor.getName().length() > 100) {
            throw new IllegalArgumentException("Doctor name exceeds maximum length.");
        }
        doctor.setName(doctor.getName().trim());
        if (doctor.getSpecialization() == null || doctor.getSpecialization().isBlank()) {
            throw new IllegalArgumentException("Doctor specialization is required.");
        }
        String specialization = doctor.getSpecialization().trim();
        doctor.setSpecialization(specialization);

        if (doctor.getGender() == null || doctor.getGender().isBlank()) {
            doctor.setGender("Other");
        } else {
            String gender = doctor.getGender().trim();
            boolean validGender = GENDERS.stream()
                    .anyMatch(g -> g.equalsIgnoreCase(gender));
            if (!validGender) {
                throw new IllegalArgumentException("Gender must be Male, Female, or Other.");
            }
            doctor.setGender(gender);
        }
        if (doctor.getPhone() != null && !doctor.getPhone().isBlank()) {
            String phone = doctor.getPhone().trim();
            if (phone.length() < 6 || phone.length() > 20) {
                throw new IllegalArgumentException("Phone number length must be between 6 and 20 characters.");
            }
            doctor.setPhone(phone);
        }
    }
}
