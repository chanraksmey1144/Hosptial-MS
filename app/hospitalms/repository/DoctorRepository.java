package hospitalms.repository;

import hospitalms.config.DBConnection;
import hospitalms.model.Doctor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DoctorRepository {
    public boolean save(Doctor doctor) {
        String sql = "INSERT INTO tbdoctors(name, gender, specialization, phone) VALUES(?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, doctor.getName());
            ps.setString(2, doctor.getGender());
            ps.setString(3, doctor.getSpecialization());
            ps.setString(4, doctor.getPhone());
            return RepositoryUtil.executeInsert(ps, doctor::setId);
        } catch (Exception e) {
            System.out.println("DoctorRepository.save error: " + e.getMessage());
            return false;
        }
    }

    public List<Doctor> findAll() {
        List<Doctor> result = new ArrayList<>();
        String sql = "SELECT * FROM tbdoctors";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Doctor(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("gender"),
                        rs.getString("specialization"),
                        rs.getString("phone")
                ));
            }
        } catch (Exception e) {
            System.out.println("DoctorRepository.findAll error: " + e.getMessage());
        }
        return result;
    }

    public boolean update(Doctor doctor) {
        String sql = "UPDATE tbdoctors SET name=?, gender=?, specialization=?, phone=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, doctor.getName());
            ps.setString(2, doctor.getGender());
            ps.setString(3, doctor.getSpecialization());
            ps.setString(4, doctor.getPhone());
            ps.setInt(5, doctor.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("DoctorRepository.update error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM tbdoctors WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("DoctorRepository.delete error: " + e.getMessage());
            return false;
        }
    }
}
