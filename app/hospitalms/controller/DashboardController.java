package hospitalms.controller;

import hospitalms.service.PatientService;

public class DashboardController {
    private final PatientService patientService = new PatientService();

    public int getPatientCount() {
        return patientService.listPatients().size();
    }
}
