package hospitalms.controller;

import hospitalms.model.Doctor;
import hospitalms.service.DoctorService;
import java.util.List;

public class DoctorController {
    private final DoctorService service = new DoctorService();

    public boolean createDoctor(Doctor doctor) {
        return service.addDoctor(doctor);
    }

    public List<Doctor> getDoctors() {
        return service.getDoctors();
    }

    public boolean modifyDoctor(Doctor doctor) {
        return service.updateDoctor(doctor);
    }

    public boolean removeDoctor(int doctorId) {
        return service.deleteDoctor(doctorId);
    }
}
