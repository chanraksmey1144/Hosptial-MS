package hospitalms.controller;

import hospitalms.model.Patient;
import hospitalms.service.PatientService;
import java.util.List;

public class PatientController {
    private final PatientService service = new PatientService();

    public boolean createPatient(Patient patient) {
        return service.registerPatient(patient);
    }

    public List<Patient> getPatients() {
        return service.listPatients();
    }

    public boolean modifyPatient(Patient patient) {
        return service.updatePatient(patient);
    }

    public boolean removePatient(int patientId) {
        return service.removePatient(patientId);
    }
}
