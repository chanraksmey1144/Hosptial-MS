package hospitalms.domain;

public class LabTest {
    private int id;
    private String testName;
    private double cost;

    public LabTest() {}
    public LabTest(int id, String testName, double cost) {
        this.id = id;
        this.testName = testName;
        this.cost = cost;
    }
    public LabTest(String testName, double cost) {
        this.testName = testName;
        this.cost = cost;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }
    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }
}
