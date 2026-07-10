package hospitalms.repository;

import hospitalms.config.DBConnection;
import hospitalms.model.Patient;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PatientRepository {
    public boolean save(Patient patient) {
        String sql = "INSERT INTO tbpatients(name, gender, age, phone, address) VALUES(?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, patient.getName());
            ps.setString(2, patient.getGender());
            ps.setInt(3, patient.getAge());
            ps.setString(4, patient.getPhone());
            ps.setString(5, patient.getAddress());
            return RepositoryUtil.executeInsert(ps, patient::setId);
        } catch (Exception e) {
            System.out.println("PatientRepository.save error: " + e.getMessage());
            return false;
        }
    }

    public List<Patient> findAll() {
        List<Patient> result = new ArrayList<>();
        String sql = "SELECT * FROM tbpatients";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Patient(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("gender"),
                        rs.getInt("age"),
                        rs.getString("phone"),
                        rs.getString("address")
                ));
            }
        } catch (Exception e) {
            System.out.println("PatientRepository.findAll error: " + e.getMessage());
        }
        return result;
    }

    public boolean update(Patient patient) {
        String sql = "UPDATE tbpatients SET name=?, gender=?, age=?, phone=?, address=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patient.getName());
            ps.setString(2, patient.getGender());
            ps.setInt(3, patient.getAge());
            ps.setString(4, patient.getPhone());
            ps.setString(5, patient.getAddress());
            ps.setInt(6, patient.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("PatientRepository.update error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM tbpatients WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("PatientRepository.delete error: " + e.getMessage());
            return false;
        }
    }
}
