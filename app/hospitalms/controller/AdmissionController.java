package hospitalms.controller;

import hospitalms.domain.Admission;
import hospitalms.domain.WardOccupancy;
import hospitalms.service.AdmissionService;
import java.util.List;

public class AdmissionController {
    private final AdmissionService service = new AdmissionService();

    public boolean createAdmission(Admission admission) {
        return service.admitPatient(admission);
    }

    public List<Admission> getAdmissions() {
        return service.listAdmissions();
    }

    public List<WardOccupancy> getWardOccupancy() {
        return service.listWardOccupancy();
    }

    public boolean updateAdmission(Admission admission) {
        return service.updateAdmission(admission);
    }

    public boolean dischargeAdmission(int admissionId, String dischargeDate) {
        return service.dischargeAdmission(admissionId, dischargeDate);
    }

    public boolean deleteAdmission(int admissionId) {
        return service.removeAdmission(admissionId);
    }
}
