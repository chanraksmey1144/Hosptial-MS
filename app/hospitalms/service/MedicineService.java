package hospitalms.service;

import hospitalms.domain.Medicine;
import hospitalms.repository.MedicineRepository;
import java.util.List;

public class MedicineService {
    private final MedicineRepository repository = new MedicineRepository();

    public boolean addMedicine(Medicine medicine) {
        if (medicine.getName() == null || medicine.getName().isBlank()) {
            throw new IllegalArgumentException("Medicine name is required.");
        }
        boolean created = repository.save(medicine);
        if (created) {
            TelegramService.sendMessageAsync(
                "💊 New medicine added: " + medicine.getName() +
                "\n Category: " + medicine.getCategory() +
                "\n Stock: " + medicine.getStock() +
                "\n Price: $" + medicine.getPrice()
            );
        }
        return created;
    }
    public List<Medicine> listMedicines() {
        return repository.findAll();
    }
    public boolean updateMedicine(Medicine medicine) {
        boolean updated = repository.update(medicine);
        if (updated) {
            TelegramService.sendMessageAsync(
                "✏️ Medicine updated: " + medicine.getName() + 
                "\n (ID=" + medicine.getId() + ")"
            );
        }
        return updated;
    }
    public boolean removeMedicine(int medicineId) {
        boolean removed = repository.delete(medicineId);
        if (removed) {
            TelegramService.sendMessageAsync("🗑 Medicine deleted: ID=" + medicineId);
        }
        return removed;
    }
}
