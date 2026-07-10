package hospitalms.service;

import hospitalms.domain.Medicine;
import hospitalms.repository.MedicineRepository;
import java.util.List;
import java.util.Set;

public class PharmacyService {
    private final MedicineRepository repository = new MedicineRepository();
    private static final Set<String> CATEGORIES = Set.of(
        "Antibiotic", "Painkiller", "Antiviral", "Vitamin", 
        "Antacid", "Antiseptic", "Other"
    );
    private static final int MAX_STOCK = 10000;

    public List<Medicine> listMedicines() {
        return repository.findAll();
    }
    public boolean addMedicine(Medicine medicine) {
        validateMedicine(medicine);
        boolean added = repository.save(medicine);
        if (added) {
            TelegramService.sendMessageAsync(
                "💊 Pharmacy medicine added: " + 
                "\n ID: " + medicine.getId() +
                "\n Name: " + medicine.getName() +
                "\n Category: " + medicine.getCategory() +
                "\n Stock: " + medicine.getStock() +
                "\n Price: $" + String.format("%.2f", medicine.getPrice())
            );
        }
        return added;
    }
    public boolean updateMedicine(Medicine medicine) {
        validateMedicine(medicine);
        boolean updated = repository.update(medicine);
        if (updated) {
            TelegramService.sendMessageAsync(
                "✏️ Pharmacy medicine updated: " +
                "\n ID:                " + medicine.getId() +
                "\n Name:              " + medicine.getName() +
                "\n Category:          " + medicine.getCategory() +
                "\n Stock:             " + medicine.getStock() +
                "\n Price:             $" + String.format("%.2f", medicine.getPrice())
            );
        }
        return updated;
    }
    public boolean deleteMedicine(int medicineId) {
        if (medicineId <= 0) {
            throw new IllegalArgumentException("Medicine ID is required.");
        }
        boolean deleted = repository.delete(medicineId);
        if (deleted) {
            TelegramService.sendMessageAsync(
                "🗑 Pharmacy medicine deleted: " +
                "\n ID :           " + medicineId 
            );
        }
        return deleted;
    }
    private void validateMedicine(Medicine medicine) {
        if (medicine == null) {
            throw new IllegalArgumentException("Medicine information is required.");
        }
        if (medicine.getName() == null || medicine.getName().isBlank()) {
            throw new IllegalArgumentException("Medicine name is required.");
        }
        if (medicine.getName().length() > 100) {
            throw new IllegalArgumentException("Medicine name exceeds maximum length.");
        }
        medicine.setName(medicine.getName().trim());

        if (medicine.getCategory() == null || medicine.getCategory().isBlank()) {
            medicine.setCategory("Other");
        } else {
            String category = medicine.getCategory().trim();
            medicine.setCategory(category);
        }
        if (medicine.getStock() < 0) {
            throw new IllegalArgumentException("Medicine stock cannot be negative.");
        }
        if (medicine.getStock() > MAX_STOCK) {
            throw new IllegalArgumentException("Medicine stock exceeds maximum limit.");
        }
        if (medicine.getPrice() <= 0) {
            throw new IllegalArgumentException("Medicine price must be positive.");
        }
        if (medicine.getPrice() > 10000) {
            throw new IllegalArgumentException("Medicine price exceeds maximum limit.");
        }
    }
}
