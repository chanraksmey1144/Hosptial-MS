package hospitalms.dao;

import hospitalms.config.DBConnection;
import hospitalms.model.Appointment;
import hospitalms.service.TelegramService;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {
    // INSERT
    public boolean addAppointment(Appointment a) {
        String sql = "INSERT INTO tbappointments(patient_id, doctor_id, appointment_date, appointment_time, status) VALUES(?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, a.getPatientId());
            ps.setInt(2, a.getDoctorId());
            ps.setString(3, a.getDate());
            ps.setString(4, a.getTime());
            ps.setString(5, a.getStatus());
            int row = ps.executeUpdate();
            if (row > 0) {
                TelegramService.sendMessageAsync(
                        "📅 New Appointment Created\n" +
                        "Patient ID: " + a.getPatientId() +
                        "\nDoctor ID: " + a.getDoctorId() +
                        "\nDate: " + a.getDate() +
                        "\nTime: " + a.getTime() +
                        "\nStatus: " + a.getStatus()
                );
                return true;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
    // SELECT ALL
    public List<Appointment> getAllAppointments() {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT * FROM tbappointments";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Appointment a = new Appointment(
                        rs.getInt("id"),
                        rs.getInt("patient_id"),
                        rs.getInt("doctor_id"),
                        rs.getString("appointment_date"),
                        rs.getString("appointment_time"),
                        rs.getString("status")
                );
                list.add(a);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return list;
    }
    // UPDATE
    public boolean updateAppointment(Appointment a) {
        String sql = "UPDATE tbappointments SET patient_id=?, doctor_id=?, appointment_date=?, appointment_time=?, status=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, a.getPatientId());
            ps.setInt(2, a.getDoctorId());
            ps.setString(3, a.getDate());
            ps.setString(4, a.getTime());
            ps.setString(5, a.getStatus());
            ps.setInt(6, a.getId());
            int row = ps.executeUpdate();
            if (row > 0) {
                TelegramService.sendMessageAsync(
                        "✏️ Appointment Updated\n" +
                        "ID: " + a.getId() +
                        "\nPatient ID: " + a.getPatientId() +
                        "\nDoctor ID: " + a.getDoctorId() +
                        "\nDate: " + a.getDate() +
                        "\nTime: " + a.getTime() +
                        "\nStatus: " + a.getStatus()
                );
                return true;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
    // DELETE
    public boolean deleteAppointment(int id) {
        String sql = "DELETE FROM tbappointments WHERE id=?";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            int row = ps.executeUpdate();
            if (row > 0) {
                TelegramService.sendMessageAsync(
                        "🗑 Appointment Deleted\nID: " + id+
                        "\nAll related information has been removed from the system."
                        
                );
                return true;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
}
