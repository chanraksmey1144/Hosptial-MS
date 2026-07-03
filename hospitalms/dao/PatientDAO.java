package hospitalms.dao;

import hospitalms.config.DBConnection;
import hospitalms.model.Patient;
import hospitalms.service.TelegramService;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {
    // INSERT
    public boolean addPatient(Patient p) {
        String sql = "INSERT INTO tbpatients(name, gender, age, phone, address) VALUES(?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, p.getName());
            ps.setString(2, p.getGender());
            ps.setInt(3, p.getAge());
            ps.setString(4, p.getPhone());
            ps.setString(5, p.getAddress());
            int row = ps.executeUpdate();
            if (row > 0) {
                TelegramService.sendMessageAsync(
                    "🏥 New Patient Added\n" +
                    "Name: " + p.getName() +
                    "\nGender: " + p.getGender() +
                    "\nAge: " + p.getAge() +
                    "\nPhone: " + p.getPhone() +
                    "\nAddress: " + p.getAddress()
                );
                return true;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
    // SELECT ALL
    public List<Patient> getAllPatients() {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM tbpatients";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Patient p = new Patient(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("gender"),
                        rs.getInt("age"),
                        rs.getString("phone"),
                        rs.getString("address")
                );
                list.add(p);
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return list;
    }
    // UPDATE
    public boolean updatePatient(Patient p) {
        String sql = "UPDATE tbpatients SET name=?, gender=?, age=?, phone=?, address=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, p.getName());
            ps.setString(2, p.getGender());
            ps.setInt(3, p.getAge());
            ps.setString(4, p.getPhone());
            ps.setString(5, p.getAddress());
            ps.setInt(6, p.getId());
            int row = ps.executeUpdate();
            if (row > 0) {
                TelegramService.sendMessageAsync(
                    "✏️ Patient Updated\n" +
                    "ID: " + p.getId() +
                    "\nName: " + p.getName()+
                    "\nGender: "+ p.getGender()+
                    "\nAge: " + p.getAge()+
                    "\nPhone: " + p.getPhone()+
                    "\nAddress: " + p.getAddress()
                );
                return true;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
    // DELETE
    public boolean deletePatient(int id) {
        String sql = "DELETE FROM tbpatients WHERE id=?";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            int row = ps.executeUpdate();
            if (row > 0) {
                TelegramService.sendMessageAsync(
                    "🗑 Patient Deleted\nID: " + id
                );
                return true;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
}
