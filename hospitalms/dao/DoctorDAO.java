package hospitalms.dao;

import hospitalms.config.DBConnection;
import hospitalms.model.Doctor;
import hospitalms.service.TelegramService;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {
    // INSERT
    public boolean addDoctor(Doctor d) {
        String sql = "INSERT INTO tbdoctors(name, gender, specialization, phone) VALUES(?,?,?,?)";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, d.getName());
            ps.setString(2, d.getGender());
            ps.setString(3, d.getSpecialization());
            ps.setString(4, d.getPhone());
            int row = ps.executeUpdate();
            if (row > 0) {

                TelegramService.sendMessageAsync(
                        "👨‍⚕️ New Doctor Added\n" +
                        "Name: " + d.getName() +
                        "\nGender: " + d.getGender() +
                        "\nSpecialization: " + d.getSpecialization() +
                        "\nPhone: " + d.getPhone()
                );
                return true;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
    // SELECT ALL
    public List<Doctor> getAllDoctors() {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM tbdoctors";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Doctor d = new Doctor(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("gender"),
                        rs.getString("specialization"),
                        rs.getString("phone")
                );
                list.add(d);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return list;
    }
    // UPDATE
    public boolean updateDoctor(Doctor d) {

        String sql = "UPDATE tbdoctors SET name=?, gender=?, specialization=?, phone=? WHERE id=?";

        try (Connection conn = DBConnection.getConnection()) {

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, d.getName());
            ps.setString(2, d.getGender());
            ps.setString(3, d.getSpecialization());
            ps.setString(4, d.getPhone());
            ps.setInt(5, d.getId());

            int row = ps.executeUpdate();

            if (row > 0) {

                TelegramService.sendMessageAsync(
                        "✏️ Doctor Updated\n" +
                        "ID: " + d.getId() +
                        "\nName: " + d.getName() +
                         "\nGender: " + d.getGender() +
                        "\nSpecialization: " + d.getSpecialization() +
                        "\nPhone: " + d.getPhone()
                );
                return true;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
    // DELETE
    public boolean deleteDoctor(int id) {
        String sql = "DELETE FROM tbdoctors WHERE id=?";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            int row = ps.executeUpdate();
            if (row > 0) {
                TelegramService.sendMessageAsync(
                        "🗑 Doctor Deleted\nID: " + id
                );
                return true;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
}
