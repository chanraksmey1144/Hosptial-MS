package hospitalms.repository;

import hospitalms.config.DBConnection;
import hospitalms.domain.Ward;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class WardRepository {
    public boolean save(Ward ward) {
        String sql = "INSERT INTO tbwards(name, capacity, type) VALUES(?,?,?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ward.getName());
            ps.setInt(2, ward.getCapacity());
            ps.setString(3, ward.getType());
            return RepositoryUtil.executeInsert(ps, ward::setId);
        } catch (Exception e) {
            System.out.println("WardRepository.save error: " + e.getMessage());
            return false;
        }
    }

    public List<Ward> findAll() {
        List<Ward> result = new ArrayList<>();
        String sql = "SELECT * FROM tbwards";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Ward(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("capacity"),
                        rs.getString("type")
                ));
            }
        } catch (Exception e) {
            System.out.println("WardRepository.findAll error: " + e.getMessage());
        }
        return result;
    }

    public boolean update(Ward ward) {
        String sql = "UPDATE tbwards SET name=?, capacity=?, type=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ward.getName());
            ps.setInt(2, ward.getCapacity());
            ps.setString(3, ward.getType());
            ps.setInt(4, ward.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("WardRepository.update error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM tbwards WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("WardRepository.delete error: " + e.getMessage());
            return false;
        }
    }
}
