package hospitalms.repository;

import hospitalms.config.DBConnection;
import hospitalms.domain.Admission;
import hospitalms.domain.WardOccupancy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AdmissionRepository {
    public boolean save(Admission admission) {
        String sql = """
            INSERT INTO tbadmissions(patient_id, ward_id, bed_number, admission_date,
                discharge_date, diagnosis, status)
            VALUES(?,?,?,?,?,?,?)
        """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            bindAdmission(ps, admission);
            return RepositoryUtil.executeInsert(ps, admission::setId);
        } catch (Exception e) {
            System.out.println("AdmissionRepository.save error: " + e.getMessage());
            return false;
        }
    }

    public List<Admission> findAll() {
        List<Admission> result = new ArrayList<>();
        String sql = """
            SELECT a.id, a.patient_id, p.name AS patient_name, a.ward_id, w.name AS ward_name,
                a.bed_number, a.admission_date, a.discharge_date, a.diagnosis, a.status
            FROM tbadmissions a
            INNER JOIN tbpatients p ON p.id = a.patient_id
            INNER JOIN tbwards w ON w.id = a.ward_id
            ORDER BY CASE WHEN a.status = 'Admitted' THEN 0 ELSE 1 END,
                a.admission_date DESC, a.id DESC
        """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapAdmission(rs));
            }
        } catch (Exception e) {
            System.out.println("AdmissionRepository.findAll error: " + e.getMessage());
        }
        return result;
    }

    public boolean update(Admission admission) {
        String sql = """
            UPDATE tbadmissions
            SET patient_id=?, ward_id=?, bed_number=?, admission_date=?, discharge_date=?,
                diagnosis=?, status=?
            WHERE id=?
        """;
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bindAdmission(ps, admission);
            ps.setInt(8, admission.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("AdmissionRepository.update error: " + e.getMessage());
            return false;
        }
    }

    public boolean discharge(int admissionId, String dischargeDate) {
        String sql = "UPDATE tbadmissions SET discharge_date=?, status='Discharged' WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dischargeDate);
            ps.setInt(2, admissionId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("AdmissionRepository.discharge error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int admissionId) {
        String sql = "DELETE FROM tbadmissions WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, admissionId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("AdmissionRepository.delete error: " + e.getMessage());
            return false;
        }
    }

    public boolean hasActiveAdmissionForPatient(int patientId, int excludingAdmissionId) {
        String sql = """
            SELECT COUNT(*) AS total
            FROM tbadmissions
            WHERE patient_id=? AND status='Admitted' AND id<>?
        """;
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setInt(2, excludingAdmissionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt("total") > 0;
            }
        } catch (Exception e) {
            System.out.println("AdmissionRepository.hasActiveAdmissionForPatient error: " + e.getMessage());
            return false;
        }
    }

    public boolean isBedOccupied(int wardId, int bedNumber, int excludingAdmissionId) {
        String sql = """
            SELECT COUNT(*) AS total
            FROM tbadmissions
            WHERE ward_id=? AND bed_number=? AND status='Admitted' AND id<>?
        """;
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, wardId);
            ps.setInt(2, bedNumber);
            ps.setInt(3, excludingAdmissionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt("total") > 0;
            }
        } catch (Exception e) {
            System.out.println("AdmissionRepository.isBedOccupied error: " + e.getMessage());
            return false;
        }
    }

    public int countActiveAdmissionsForWard(int wardId, int excludingAdmissionId) {
        String sql = """
            SELECT COUNT(*) AS total
            FROM tbadmissions
            WHERE ward_id=? AND status='Admitted' AND id<>?
        """;
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, wardId);
            ps.setInt(2, excludingAdmissionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        } catch (Exception e) {
            System.out.println("AdmissionRepository.countActiveAdmissionsForWard error: " + e.getMessage());
            return 0;
        }
    }

    public int findWardCapacity(int wardId) {
        String sql = "SELECT capacity FROM tbwards WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, wardId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("capacity") : -1;
            }
        } catch (Exception e) {
            System.out.println("AdmissionRepository.findWardCapacity error: " + e.getMessage());
            return -1;
        }
    }

    public List<WardOccupancy> findWardOccupancy() {
        List<WardOccupancy> result = new ArrayList<>();
        String sql = """
            SELECT w.id, w.name, w.type, w.capacity, COALESCE(COUNT(a.id), 0) AS occupied
            FROM tbwards w
            LEFT JOIN tbadmissions a ON a.ward_id = w.id AND a.status = 'Admitted'
            GROUP BY w.id, w.name, w.type, w.capacity
            ORDER BY w.name
        """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new WardOccupancy(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("type"),
                        rs.getInt("capacity"),
                        rs.getInt("occupied")));
            }
        } catch (Exception e) {
            System.out.println("AdmissionRepository.findWardOccupancy error: " + e.getMessage());
        }
        return result;
    }

    private void bindAdmission(PreparedStatement ps, Admission admission) throws Exception {
        ps.setInt(1, admission.getPatientId());
        ps.setInt(2, admission.getWardId());
        ps.setInt(3, admission.getBedNumber());
        ps.setString(4, admission.getAdmissionDate());
        if (admission.getDischargeDate() == null || admission.getDischargeDate().isBlank()) {
            ps.setNull(5, Types.DATE);
        } else {
            ps.setString(5, admission.getDischargeDate());
        }
        ps.setString(6, admission.getDiagnosis());
        ps.setString(7, admission.getStatus());
    }

    private Admission mapAdmission(ResultSet rs) throws Exception {
        return new Admission(
                rs.getInt("id"),
                rs.getInt("patient_id"),
                rs.getString("patient_name"),
                rs.getInt("ward_id"),
                rs.getString("ward_name"),
                rs.getInt("bed_number"),
                rs.getString("admission_date"),
                rs.getString("discharge_date"),
                rs.getString("diagnosis"),
                rs.getString("status"));
    }
}
