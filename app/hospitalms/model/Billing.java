package hospitalms.model;

public class Billing {

    private int id;
    private int patientId;
    private int doctorId;
    private String patientName;
    private String doctorName;
    private String service;
    private double amount;
    private String date;
    private String status;
    public Billing() {}
    public Billing(int id, int patientId, int doctorId, String service, double amount, String date, String status) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.service = service;
        this.amount = amount;
        this.date = date;
        this.status = status;
    }
    public Billing(int id, int patientId, String patientName, int doctorId, String doctorName, String service, double amount, String date, String status) {
        this(id, patientId, doctorId, service, amount, date, status);
        this.patientName = patientName;
        this.doctorName = doctorName;
    }

    public Billing(int patientId, int doctorId, String service, double amount, String date, String status) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.service = service;
        this.amount = amount;
        this.date = date;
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
    public int getDoctorId() { 
        return doctorId; 
    }
    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }
    public String getPatientName() {
        return patientName;
    }
    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }
    public String getDoctorName() {
        return doctorName;
    }
    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }
    public String getService() { 
        return service; 
    }
    public void setService(String service) {
        this.service = service;
    }
    public double getAmount() { 
        return amount; 
    }
    public void setAmount(double amount) {
        this.amount = amount;
    }
    public String getDate() { 
        return date; 
    }
    public void setDate(String date) {
        this.date = date;
    }
    public String getStatus() { 
        return status; 
    }
    public void setStatus(String status) {
        this.status = status;
    }
}
