package hospitalms.service;

import hospitalms.domain.Ward;
import hospitalms.repository.AdmissionRepository;
import hospitalms.repository.WardRepository;
import java.util.List;

public class WardService {
    private final WardRepository repository = new WardRepository();
    private final AdmissionRepository admissionRepository = new AdmissionRepository();

    public boolean addWard(Ward ward) {
        validateWard(ward);
        boolean created = repository.save(ward);
        if (created) {
            TelegramService.sendMessageAsync(
                    "New ward configured: " + ward.getName()
                    + "\nCapacity: " + ward.getCapacity()
                    + "\nType: " + ward.getType());
        }
        return created;
    }

    public List<Ward> listWards() {
        return repository.findAll();
    }

    public boolean updateWard(Ward ward) {
        validateWard(ward);
        int activeAdmissions = admissionRepository.countActiveAdmissionsForWard(ward.getId(), 0);
        if (ward.getCapacity() < activeAdmissions) {
            throw new IllegalArgumentException("Ward capacity cannot be lower than active admissions.");
        }
        boolean updated = repository.update(ward);
        if (updated) {
            TelegramService.sendMessageAsync(
                    "Ward updated: " + ward.getName()
                    + "\nCapacity: " + ward.getCapacity()
                    + "\nType: " + ward.getType());
        }
        return updated;
    }

    public boolean removeWard(int wardId) {
        if (admissionRepository.countActiveAdmissionsForWard(wardId, 0) > 0) {
            throw new IllegalArgumentException("Discharge or transfer active patients before deleting this ward.");
        }
        boolean removed = repository.delete(wardId);
        if (removed) {
            TelegramService.sendMessageAsync("Ward removed: ID=" + wardId);
        }
        return removed;
    }

    private void validateWard(Ward ward) {
        if (ward == null) {
            throw new IllegalArgumentException("Ward information is required.");
        }
        if (ward.getName() == null || ward.getName().isBlank()) {
            throw new IllegalArgumentException("Ward name is required.");
        }
        if (ward.getCapacity() <= 0) {
            throw new IllegalArgumentException("Ward capacity must be greater than zero.");
        }
        if (ward.getType() == null || ward.getType().isBlank()) {
            throw new IllegalArgumentException("Ward type is required.");
        }
        ward.setName(ward.getName().trim());
        ward.setType(ward.getType().trim());
    }
}
