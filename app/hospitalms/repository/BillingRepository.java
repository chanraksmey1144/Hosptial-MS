package hospitalms.repository;

import hospitalms.config.DBConnection;
import hospitalms.model.Billing;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BillingRepository {
    public boolean save(Billing billing) {
        String sql = "INSERT INTO tbbilling(patient_id, doctor_id, service, amount, date, status) VALUES(?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, billing.getPatientId());
            ps.setInt(2, billing.getDoctorId());
            ps.setString(3, billing.getService());
            ps.setDouble(4, billing.getAmount());
            ps.setString(5, billing.getDate());
            ps.setString(6, billing.getStatus());
            return RepositoryUtil.executeInsert(ps, billing::setId);
        } catch (Exception e) {
            System.out.println("BillingRepository.save error: " + e.getMessage());
            return false;
        }
    }

    public List<Billing> findAll() {
        List<Billing> result = new ArrayList<>();
        String sql = """
            SELECT b.id, b.patient_id, p.name AS patient_name, b.doctor_id, d.name AS doctor_name,
                b.service, b.amount, b.date, b.status
            FROM tbbilling b
            INNER JOIN tbpatients p ON p.id = b.patient_id
            INNER JOIN tbdoctors d ON d.id = b.doctor_id
            ORDER BY b.date DESC, b.id DESC
        """;
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Billing(
                        rs.getInt("id"),
                        rs.getInt("patient_id"),
                        rs.getString("patient_name"),
                        rs.getInt("doctor_id"),
                        rs.getString("doctor_name"),
                        rs.getString("service"),
                        rs.getDouble("amount"),
                        rs.getString("date"),
                        rs.getString("status")
                ));
            }
        } catch (Exception e) {
            System.out.println("BillingRepository.findAll error: " + e.getMessage());
        }
        return result;
    }

    public boolean update(Billing billing) {
        String sql = "UPDATE tbbilling SET patient_id=?, doctor_id=?, service=?, amount=?, date=?, status=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, billing.getPatientId());
            ps.setInt(2, billing.getDoctorId());
            ps.setString(3, billing.getService());
            ps.setDouble(4, billing.getAmount());
            ps.setString(5, billing.getDate());
            ps.setString(6, billing.getStatus());
            ps.setInt(7, billing.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("BillingRepository.update error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM tbbilling WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("BillingRepository.delete error: " + e.getMessage());
            return false;
        }
    }
}
