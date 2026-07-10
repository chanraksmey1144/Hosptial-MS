package hospitalms.repository;

import hospitalms.config.DBConnection;
import hospitalms.model.Appointment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AppointmentRepository {
    public boolean save(Appointment appointment) {
        String sql = "INSERT INTO tbappointments(patient_id, doctor_id, appointment_date, appointment_time, status) VALUES(?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, appointment.getPatientId());
            ps.setInt(2, appointment.getDoctorId());
            ps.setString(3, appointment.getDate());
            ps.setString(4, appointment.getTime());
            ps.setString(5, appointment.getStatus());
            return RepositoryUtil.executeInsert(ps, appointment::setId);
        } catch (Exception e) {
            System.out.println("AppointmentRepository.save error: " + e.getMessage());
            return false;
        }
    }

    public List<Appointment> findAll() {
        List<Appointment> result = new ArrayList<>();
        String sql = """
            SELECT a.id, a.patient_id, p.name AS patient_name, a.doctor_id, d.name AS doctor_name,
                a.appointment_date, a.appointment_time, a.status
            FROM tbappointments a
            INNER JOIN tbpatients p ON p.id = a.patient_id
            INNER JOIN tbdoctors d ON d.id = a.doctor_id
            ORDER BY a.appointment_date DESC, a.appointment_time DESC, a.id DESC
        """;
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Appointment(
                        rs.getInt("id"),
                        rs.getInt("patient_id"),
                        rs.getString("patient_name"),
                        rs.getInt("doctor_id"),
                        rs.getString("doctor_name"),
                        rs.getString("appointment_date"),
                        rs.getString("appointment_time"),
                        rs.getString("status")
                ));
            }
        } catch (Exception e) {
            System.out.println("AppointmentRepository.findAll error: " + e.getMessage());
        }
        return result;
    }

    public boolean update(Appointment appointment) {
        String sql = "UPDATE tbappointments SET patient_id=?, doctor_id=?, appointment_date=?, appointment_time=?, status=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointment.getPatientId());
            ps.setInt(2, appointment.getDoctorId());
            ps.setString(3, appointment.getDate());
            ps.setString(4, appointment.getTime());
            ps.setString(5, appointment.getStatus());
            ps.setInt(6, appointment.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("AppointmentRepository.update error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM tbappointments WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("AppointmentRepository.delete error: " + e.getMessage());
            return false;
        }
    }
}
