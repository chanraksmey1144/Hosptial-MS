package hospitalms.repository;

import hospitalms.config.DBConnection;
import hospitalms.domain.Medicine;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class MedicineRepository {
    public boolean save(Medicine medicine) {
        String sql = "INSERT INTO tbmedicine(name, category, stock, price) VALUES(?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, medicine.getName());
            ps.setString(2, medicine.getCategory());
            ps.setInt(3, medicine.getStock());
            ps.setDouble(4, medicine.getPrice());
            return RepositoryUtil.executeInsert(ps, medicine::setId);
        } catch (Exception e) {
            System.out.println("MedicineRepository.save error: " + e.getMessage());
            return false;
        }
    }

    public List<Medicine> findAll() {
        List<Medicine> result = new ArrayList<>();
        String sql = "SELECT * FROM tbmedicine";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Medicine(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getInt("stock"),
                        rs.getDouble("price")
                ));
            }
        } catch (Exception e) {
            System.out.println("MedicineRepository.findAll error: " + e.getMessage());
        }
        return result;
    }

    public boolean update(Medicine medicine) {
        String sql = "UPDATE tbmedicine SET name=?, category=?, stock=?, price=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, medicine.getName());
            ps.setString(2, medicine.getCategory());
            ps.setInt(3, medicine.getStock());
            ps.setDouble(4, medicine.getPrice());
            ps.setInt(5, medicine.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("MedicineRepository.update error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM tbmedicine WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("MedicineRepository.delete error: " + e.getMessage());
            return false;
        }
    }
}
