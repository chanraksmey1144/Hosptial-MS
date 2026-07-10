package hospitalms.domain;

public class Prescription {
    private int id;
    private int patientId;
    private int doctorId;
    private String medication;
    private String notes;

    public Prescription() {}
    public Prescription(int id, int patientId, int doctorId, String medication, String notes) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.medication = medication;
        this.notes = notes;
    }
    public Prescription(int patientId, int doctorId, String medication, String notes) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.medication = medication;
        this.notes = notes;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }
    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }
    public String getMedication() { return medication; }
    public void setMedication(String medication) { this.medication = medication; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
