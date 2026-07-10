package hospitalms.service;

import hospitalms.model.Appointment;
import hospitalms.repository.AppointmentRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;

public class AppointmentService {
    private final AppointmentRepository repository = new AppointmentRepository();
    private static final Set<String> STATUSES = Set.of("Scheduled", "Confirmed", "Completed", "Cancelled");

    public boolean scheduleAppointment(Appointment appointment) {
        validateAppointment(appointment);
        boolean created = repository.save(appointment);
        if (created) {
            TelegramService.sendMessageAsync(
                "📅 Appointment scheduled " +
                "\nID :                      " + appointment.getId() + 
                "\nPatient ID :       " + appointment.getPatientId() +
                "\nDoctor ID :        " + appointment.getDoctorId() +
                "\non :                      " + appointment.getDate() +
                "\nat :                       " + appointment.getTime() +
                "\nStatus :               " + appointment.getStatus() 
            );
        }
        return created;
    }

    public List<Appointment> listAppointments() {
        return repository.findAll();
    }

    public boolean updateAppointment(Appointment appointment) {
        validateAppointment(appointment);
        boolean updated = repository.update(appointment);
        if (updated) {
            TelegramService.sendMessageAsync(
                "✏️ Appointment updated: "+
                "\nID :                      " + appointment.getId() + 
                "\nPatient ID :       " + appointment.getPatientId() +
                "\nDoctor ID :        " + appointment.getDoctorId() +
                "\non :                      " + appointment.getDate() +
                "\nat :                       " + appointment.getTime() +
                "\nStatus :               " + appointment.getStatus()
            );
        }
        return updated;
    }

    public boolean cancelAppointment(int appointmentId) {
        boolean cancelled = repository.delete(appointmentId);
        if (cancelled) {
            TelegramService.sendMessageAsync(
                "❌ Appointment canceled: "+
                "\nID :           " + appointmentId 
            );
        }
        return cancelled;
    }
    private void validateAppointment(Appointment appointment) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment information is required.");
        }
        if (appointment.getPatientId() <= 0) {
            throw new IllegalArgumentException("Patient selection is required.");
        }
        if (appointment.getDoctorId() <= 0) {
            throw new IllegalArgumentException("Doctor selection is required.");
        }
        appointment.setDate(requireDate(appointment.getDate()));
        appointment.setTime(requireTime(appointment.getTime()));
        appointment.setStatus(normalizeStatus(appointment.getStatus()));
        
        String status = appointment.getStatus();
        if (!"Completed".equalsIgnoreCase(status) && !"Cancelled".equalsIgnoreCase(status)) {
            LocalDate appointmentDate = LocalDate.parse(appointment.getDate());
            LocalTime appointmentTime = LocalTime.parse(appointment.getTime());
            if (appointmentDate.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Appointment date cannot be in the past.");
            }
            if (appointmentDate.equals(LocalDate.now()) && appointmentTime.isBefore(LocalTime.now())) {
                throw new IllegalArgumentException("Appointment time cannot be in the past for today's appointments.");
            }
        }
    }
    private String requireDate(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Appointment date is required.");
        }
        try {
            LocalDate date = LocalDate.parse(value.trim());
            return date.toString();
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Appointment date must use yyyy-MM-dd format.");
        }
    }
    private String requireTime(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Appointment time is required.");
        }
        try {
            LocalTime time = LocalTime.parse(value.trim());
            // Optionally: Check time is within business hours (e.g., 8:00 - 18:00)
            if (time.isBefore(LocalTime.of(7, 0)) || time.isAfter(LocalTime.of(19, 0))) {
                throw new IllegalArgumentException("Appointment time must be between 07:00 and 19:00.");
            }
            return time.toString();
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Appointment time must use HH:mm format.");
        }
    }

    private String normalizeStatus(String status) {
        String selected = status == null || status.isBlank() ? "Scheduled" : status.trim();
        for (String allowed : STATUSES) {
            if (allowed.equalsIgnoreCase(selected)) {
                return allowed;
            }
        }
        throw new IllegalArgumentException("Appointment status must be Scheduled, Confirmed, Completed, or Cancelled.");
    }
}
