package hospitalms.repository;

import hospitalms.config.DBConnection;
import hospitalms.domain.LabTest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class LabTestRepository {
    public boolean save(LabTest labTest) {
        String sql = "INSERT INTO tblabtests(test_name, cost) VALUES(?,?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, labTest.getTestName());
            ps.setDouble(2, labTest.getCost());
            return RepositoryUtil.executeInsert(ps, labTest::setId);
        } catch (Exception e) {
            System.out.println("LabTestRepository.save error: " + e.getMessage());
            return false;
        }
    }

    public List<LabTest> findAll() {
        List<LabTest> result = new ArrayList<>();
        String sql = "SELECT * FROM tblabtests";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new LabTest(
                        rs.getInt("id"),
                        rs.getString("test_name"),
                        rs.getDouble("cost")
                ));
            }
        } catch (Exception e) {
            System.out.println("LabTestRepository.findAll error: " + e.getMessage());
        }
        return result;
    }

    public boolean update(LabTest labTest) {
        String sql = "UPDATE tblabtests SET test_name=?, cost=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, labTest.getTestName());
            ps.setDouble(2, labTest.getCost());
            ps.setInt(3, labTest.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("LabTestRepository.update error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM tblabtests WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("LabTestRepository.delete error: " + e.getMessage());
            return false;
        }
    }
}
