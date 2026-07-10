package hospitalms.controller;

import hospitalms.domain.Medicine;
import hospitalms.service.PharmacyService;

import java.util.List;

public class PharmacyController {
    private final PharmacyService service = new PharmacyService();

    public List<Medicine> getMedicines() {
        return service.listMedicines();
    }

    public boolean addMedicine(Medicine medicine) {
        return service.addMedicine(medicine);
    }

    public boolean updateMedicine(Medicine medicine) {
        return service.updateMedicine(medicine);
    }

    public boolean deleteMedicine(int medicineId) {
        return service.deleteMedicine(medicineId);
    }
}
