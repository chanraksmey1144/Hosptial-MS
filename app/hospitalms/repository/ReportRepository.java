package hospitalms.repository;

import hospitalms.config.DBConnection;
import hospitalms.domain.Report;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ReportRepository {
    public boolean save(Report report) {
        String sql = "INSERT INTO tbreports(title, content, generated_at) VALUES(?,?,?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, report.getTitle());
            ps.setString(2, report.getContent());
            ps.setString(3, report.getGeneratedAt());
            return RepositoryUtil.executeInsert(ps, report::setId);
        } catch (Exception e) {
            System.out.println("ReportRepository.save error: " + e.getMessage());
            return false;
        }
    }

    public List<Report> findAll() {
        List<Report> result = new ArrayList<>();
        String sql = "SELECT * FROM tbreports";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Report(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("content"),
                        rs.getString("generated_at")
                ));
            }
        } catch (Exception e) {
            System.out.println("ReportRepository.findAll error: " + e.getMessage());
        }
        return result;
    }

    public boolean update(Report report) {
        String sql = "UPDATE tbreports SET title=?, content=?, generated_at=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, report.getTitle());
            ps.setString(2, report.getContent());
            ps.setString(3, report.getGeneratedAt());
            ps.setInt(4, report.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("ReportRepository.update error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM tbreports WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("ReportRepository.delete error: " + e.getMessage());
            return false;
        }
    }
}
