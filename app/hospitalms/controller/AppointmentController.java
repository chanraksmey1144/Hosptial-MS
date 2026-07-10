package hospitalms.controller;

import hospitalms.model.Appointment;
import hospitalms.service.AppointmentService;
import java.util.List;

public class AppointmentController {
    private final AppointmentService service = new AppointmentService();

    public boolean schedule(Appointment appointment) {
        return service.scheduleAppointment(appointment);
    }

    public List<Appointment> getAppointments() {
        return service.listAppointments();
    }

    public boolean update(Appointment appointment) {
        return service.updateAppointment(appointment);
    }

    public boolean cancel(int appointmentId) {
        return service.cancelAppointment(appointmentId);
    }
}
