package hospitalms.model;

public class Billing {

    private int id;
    private int patientId;
    private int doctorId;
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
    public int getPatientId() { 
        return patientId; 
    }
    public int getDoctorId() { 
        return doctorId; 
    }
    public String getService() { 
        return service; 
    }
    public double getAmount() { 
        return amount; 
    }
    public String getDate() { 
        return date; 
    }
    public String getStatus() { 
        return status; 
    }
}
