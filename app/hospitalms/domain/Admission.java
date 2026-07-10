package hospitalms.domain;

public class Admission {
    private int id;
    private int patientId;
    private String patientName;
    private int wardId;
    private String wardName;
    private int bedNumber;
    private String admissionDate;
    private String dischargeDate;
    private String diagnosis;
    private String status;

    public Admission() {
    }

    public Admission(int patientId, int wardId, int bedNumber, String admissionDate,
            String dischargeDate, String diagnosis, String status) {
        this.patientId = patientId;
        this.wardId = wardId;
        this.bedNumber = bedNumber;
        this.admissionDate = admissionDate;
        this.dischargeDate = dischargeDate;
        this.diagnosis = diagnosis;
        this.status = status;
    }

    public Admission(int id, int patientId, String patientName, int wardId, String wardName,
            int bedNumber, String admissionDate, String dischargeDate, String diagnosis,
            String status) {
        this.id = id;
        this.patientId = patientId;
        this.patientName = patientName;
        this.wardId = wardId;
        this.wardName = wardName;
        this.bedNumber = bedNumber;
        this.admissionDate = admissionDate;
        this.dischargeDate = dischargeDate;
        this.diagnosis = diagnosis;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public int getWardId() {
        return wardId;
    }

    public void setWardId(int wardId) {
        this.wardId = wardId;
    }

    public String getWardName() {
        return wardName;
    }

    public void setWardName(String wardName) {
        this.wardName = wardName;
    }

    public int getBedNumber() {
        return bedNumber;
    }

    public void setBedNumber(int bedNumber) {
        this.bedNumber = bedNumber;
    }

    public String getAdmissionDate() {
        return admissionDate;
    }

    public void setAdmissionDate(String admissionDate) {
        this.admissionDate = admissionDate;
    }

    public String getDischargeDate() {
        return dischargeDate;
    }

    public void setDischargeDate(String dischargeDate) {
        this.dischargeDate = dischargeDate;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
