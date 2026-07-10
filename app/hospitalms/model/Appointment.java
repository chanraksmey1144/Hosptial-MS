package hospitalms.model;

public class Appointment {

    private int id;
    private int patientId;
    private int doctorId;
    private String patientName;
    private String doctorName;
    private String date;
    private String time;
    private String status;
    public Appointment() {}
    public Appointment(int id, int patientId, int doctorId, String date, String time, String status) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.time = time;
        this.status = status;
    }
    public Appointment(int id, int patientId, String patientName, int doctorId, String doctorName, String date, String time, String status) {
        this(id, patientId, doctorId, date, time, status);
        this.patientName = patientName;
        this.doctorName = doctorName;
    }
    public Appointment(int patientId, int doctorId, String date, String time, String status) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.time = time;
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

    public String getDate() { 
        return date; 
    }
    public void setDate(String date) { 
        this.date = date; 
    }
    public String getTime() { 
        return time; 
    }
    public void setTime(String time) { 
        this.time = time; 
    }
    public String getStatus() { 
        return status; 
    }
    public void setStatus(String status) { 
        this.status = status; 
    }
}
