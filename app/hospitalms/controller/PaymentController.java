package hospitalms.controller;

import hospitalms.domain.Payment;
import hospitalms.service.PaymentService;

import java.util.List;

public class PaymentController {
    private final PaymentService service = new PaymentService();

    public boolean createPayment(Payment payment) {
        return service.processPayment(payment);
    }

    public List<Payment> getPayments() {
        return service.listPayments();
    }

    public boolean updatePayment(Payment payment) {
        return service.updatePayment(payment);
    }

    public boolean deletePayment(int paymentId) {
        return service.cancelPayment(paymentId);
    }
}
