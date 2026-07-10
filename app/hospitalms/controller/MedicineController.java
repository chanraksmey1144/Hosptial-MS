package hospitalms.controller;

import hospitalms.domain.Medicine;
import hospitalms.service.MedicineService;
import java.util.List;

public class MedicineController {
    private final MedicineService service = new MedicineService();

    public boolean createMedicine(Medicine medicine) {
        return service.addMedicine(medicine);
    }

    public List<Medicine> getMedicines() {
        return service.listMedicines();
    }

    public boolean updateMedicine(Medicine medicine) {
        return service.updateMedicine(medicine);
    }

    public boolean deleteMedicine(int medicineId) {
        return service.removeMedicine(medicineId);
    }
}
