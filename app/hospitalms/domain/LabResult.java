package hospitalms.domain;

public class LabResult {
    private int id;
    private int testId;
    private int patientId;
    private String testName;
    private String patientName;
    private String result;
    private String remarks;

    public LabResult() {}
    public LabResult(int id, int testId, int patientId, String result, String remarks) {
        this.id = id;
        this.testId = testId;
        this.patientId = patientId;
        this.result = result;
        this.remarks = remarks;
    }
    public LabResult(int id, int testId, String testName, int patientId, String patientName, String result, String remarks) {
        this(id, testId, patientId, result, remarks);
        this.testName = testName;
        this.patientName = patientName;
    }
    public LabResult(int testId, int patientId, String result, String remarks) {
        this.testId = testId;
        this.patientId = patientId;
        this.result = result;
        this.remarks = remarks;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTestId() { return testId; }
    public void setTestId(int testId) { this.testId = testId; }
    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }
    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
