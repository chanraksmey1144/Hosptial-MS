package hospitalms.repository;

import hospitalms.config.DBConnection;
import hospitalms.domain.Payment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PaymentRepository {
    public boolean save(Payment payment) {
        String sql = "INSERT INTO tbpayments(billing_id, amount, payment_method, status) VALUES(?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, payment.getBillingId());
            ps.setDouble(2, payment.getAmount());
            ps.setString(3, payment.getPaymentMethod());
            ps.setString(4, payment.getStatus());
            return RepositoryUtil.executeInsert(ps, payment::setId);
        } catch (Exception e) {
            System.out.println("PaymentRepository.save error: " + e.getMessage());
            return false;
        }
    }

    public List<Payment> findAll() {
        List<Payment> result = new ArrayList<>();
        String sql = """
            SELECT pay.id, pay.billing_id,
                CONCAT('Bill #', b.id, ' - ', p.name, ' - ', b.service, ' - $', FORMAT(b.amount, 2)) AS billing_summary,
                pay.amount, pay.payment_method, pay.status
            FROM tbpayments pay
            INNER JOIN tbbilling b ON b.id = pay.billing_id
            INNER JOIN tbpatients p ON p.id = b.patient_id
            ORDER BY pay.id DESC
        """;
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Payment(
                        rs.getInt("id"),
                        rs.getInt("billing_id"),
                        rs.getString("billing_summary"),
                        rs.getDouble("amount"),
                        rs.getString("payment_method"),
                        rs.getString("status")
                ));
            }
        } catch (Exception e) {
            System.out.println("PaymentRepository.findAll error: " + e.getMessage());
        }
        return result;
    }

    public boolean update(Payment payment) {
        String sql = "UPDATE tbpayments SET billing_id=?, amount=?, payment_method=?, status=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, payment.getBillingId());
            ps.setDouble(2, payment.getAmount());
            ps.setString(3, payment.getPaymentMethod());
            ps.setString(4, payment.getStatus());
            ps.setInt(5, payment.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("PaymentRepository.update error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM tbpayments WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("PaymentRepository.delete error: " + e.getMessage());
            return false;
        }
    }
}
