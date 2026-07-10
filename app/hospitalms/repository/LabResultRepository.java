package hospitalms.repository;

import hospitalms.config.DBConnection;
import hospitalms.domain.LabResult;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class LabResultRepository {
    public boolean save(LabResult labResult) {
        String sql = "INSERT INTO tblabresults(test_id, patient_id, result, remarks) VALUES(?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, labResult.getTestId());
            ps.setInt(2, labResult.getPatientId());
            ps.setString(3, labResult.getResult());
            ps.setString(4, labResult.getRemarks());
            return RepositoryUtil.executeInsert(ps, labResult::setId);
        } catch (Exception e) {
            System.out.println("LabResultRepository.save error: " + e.getMessage());
            return false;
        }
    }

    public List<LabResult> findAll() {
        List<LabResult> result = new ArrayList<>();
        String sql = """
            SELECT r.id, r.test_id, t.test_name, r.patient_id, p.name AS patient_name,
                r.result, r.remarks
            FROM tblabresults r
            INNER JOIN tblabtests t ON t.id = r.test_id
            INNER JOIN tbpatients p ON p.id = r.patient_id
            ORDER BY r.id DESC
        """;
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new LabResult(
                        rs.getInt("id"),
                        rs.getInt("test_id"),
                        rs.getString("test_name"),
                        rs.getInt("patient_id"),
                        rs.getString("patient_name"),
                        rs.getString("result"),
                        rs.getString("remarks")
                ));
            }
        } catch (Exception e) {
            System.out.println("LabResultRepository.findAll error: " + e.getMessage());
        }
        return result;
    }

    public boolean update(LabResult labResult) {
        String sql = "UPDATE tblabresults SET test_id=?, patient_id=?, result=?, remarks=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, labResult.getTestId());
            ps.setInt(2, labResult.getPatientId());
            ps.setString(3, labResult.getResult());
            ps.setString(4, labResult.getRemarks());
            ps.setInt(5, labResult.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("LabResultRepository.update error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM tblabresults WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("LabResultRepository.delete error: " + e.getMessage());
            return false;
        }
    }
}
