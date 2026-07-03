package hospitalms.dao;

import hospitalms.config.DBConnection;
import hospitalms.model.Billing;
import hospitalms.service.TelegramService;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BillingDAO {
    public boolean addBilling(Billing b) {
        String sql = "INSERT INTO tbbillings(patient_id,doctor_id,service,amount,billing_date,status) VALUES(?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, b.getPatientId());
            ps.setInt(2, b.getDoctorId());
            ps.setString(3, b.getService());
            ps.setDouble(4, b.getAmount());
            ps.setString(5, b.getDate());
            ps.setString(6, b.getStatus());
            int row = ps.executeUpdate();
            if (row > 0) {
                    TelegramService.sendMessageAsync(
                            "💰 New Bill Created\n" +
                            "Patient ID: " + b.getPatientId() +
                            "\nDoctor ID: " + b.getDoctorId() +
                            "\nService: " + b.getService() +
                            "\nAmount: $" + b.getAmount()+
                            "\nDate: " + b.getDate() +
                            "\nStatus: " + b.getStatus()
                    );
                return true;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
    public List<Billing> getAll() {
        List<Billing> list = new ArrayList<>();
        String sql = "SELECT * FROM tbbillings";
        try (Connection conn = DBConnection.getConnection()) {
            ResultSet rs = conn.prepareStatement(sql).executeQuery();
            while (rs.next()) {
                list.add(new Billing(
                        rs.getInt("id"),
                        rs.getInt("patient_id"),
                        rs.getInt("doctor_id"),
                        rs.getString("service"),
                        rs.getDouble("amount"),
                        rs.getString("billing_date"),
                        rs.getString("status")
                ));
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return list;
    }

    public boolean updateBilling(Billing b) {
        String sql = "UPDATE tbbillings SET patient_id=?,doctor_id=?,service=?,amount=?,billing_date=?,status=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, b.getPatientId());
            ps.setInt(2, b.getDoctorId());
            ps.setString(3, b.getService());
            ps.setDouble(4, b.getAmount());
            ps.setString(5, b.getDate());
            ps.setString(6, b.getStatus());
            ps.setInt(7, b.getId());
            int row = ps.executeUpdate();
            if (row > 0) {
                TelegramService.sendMessageAsync(
                        "✏️ Billing Updated\n" +
                        "ID: " + b.getId() +
                        "\nPatient ID: " + b.getPatientId() +
                        "\nDoctor ID: " + b.getDoctorId() +
                        "\nService: " + b.getService() +
                        "\nAmount: $" + b.getAmount() +
                        "\nDate: " + b.getDate() +
                        "\nStatus: " + b.getStatus()
                );
                return true;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }

    public boolean deleteBilling(int id) {
        String sql = "DELETE FROM tbbillings WHERE id=?";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            int row = ps.executeUpdate();
            if (row > 0) {
                TelegramService.sendMessageAsync(
                        "🗑 Billing Deleted\n" +
                        "ID: " + id
                );
                return true;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
}