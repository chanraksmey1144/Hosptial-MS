package hospitalms.controller;

import hospitalms.model.Billing;
import hospitalms.service.BillingService;
import java.util.List;

public class BillingController {
    private final BillingService service = new BillingService();

    public boolean createBill(Billing billing) {
        return service.generateBilling(billing);
    }

    public List<Billing> getBillings() {
        return service.listBillings();
    }

    public boolean updateBill(Billing billing) {
        return service.updateBilling(billing);
    }

    public boolean deleteBill(int billingId) {
        return service.removeBilling(billingId);
    }
}
