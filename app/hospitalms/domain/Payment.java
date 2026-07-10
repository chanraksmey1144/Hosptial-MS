package hospitalms.domain;

public class Payment {
    private int id;
    private int billingId;
    private String billingSummary;
    private double amount;
    private String paymentMethod;
    private String status;

    public Payment() {}
    public Payment(int id, int billingId, double amount, String paymentMethod, String status) {
        this.id = id;
        this.billingId = billingId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.status = status;
    }
    public Payment(int id, int billingId, String billingSummary, double amount, String paymentMethod, String status) {
        this(id, billingId, amount, paymentMethod, status);
        this.billingSummary = billingSummary;
    }
    public Payment(int billingId, double amount, String paymentMethod, String status) {
        this.billingId = billingId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.status = status;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getBillingId() { return billingId; }
    public void setBillingId(int billingId) { this.billingId = billingId; }
    public String getBillingSummary() { return billingSummary; }
    public void setBillingSummary(String billingSummary) { this.billingSummary = billingSummary; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
