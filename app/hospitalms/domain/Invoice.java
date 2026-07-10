package hospitalms.domain;

public class Invoice {
    private int id;
    private int billingId;
    private String issuedDate;
    private String status;

    public Invoice() {}
    public Invoice(int id, int billingId, String issuedDate, String status) {
        this.id = id;
        this.billingId = billingId;
        this.issuedDate = issuedDate;
        this.status = status;
    }
    public Invoice(int billingId, String issuedDate, String status) {
        this.billingId = billingId;
        this.issuedDate = issuedDate;
        this.status = status;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getBillingId() { return billingId; }
    public void setBillingId(int billingId) { this.billingId = billingId; }
    public String getIssuedDate() { return issuedDate; }
    public void setIssuedDate(String issuedDate) { this.issuedDate = issuedDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
