package hospitalms.service;

import hospitalms.domain.Payment;
import hospitalms.model.Billing;
import hospitalms.repository.BillingRepository;
import hospitalms.repository.PaymentRepository;
import java.util.List;
import java.util.Set;

public class PaymentService {
    private final PaymentRepository repository = new PaymentRepository();
    private final BillingRepository billingRepository = new BillingRepository();
    private static final Set<String> METHODS = Set.of("Cash", "Card", "Insurance");
    private static final Set<String> STATUSES = Set.of("Completed", "Pending", "Refunded", "Cancelled");

    public boolean processPayment(Payment payment) {
        validatePayment(payment);
        boolean created = repository.save(payment);
        if (created) {
            // Update billing status when payment is completed
            if ("Completed".equalsIgnoreCase(payment.getStatus())) {
                updateBillingStatus(payment.getBillingId(), "Paid");
            }
            TelegramService.sendMessageAsync(
                "💳 Payment received for billing ID " + payment.getBillingId() +
                "\n Amount: $" + payment.getAmount() +
                "\n Method: " + payment.getPaymentMethod() +
                "\n Status: " + payment.getStatus()
            );
        }
        return created;
    }
    public List<Payment> listPayments() {
        return repository.findAll();
    }
    public boolean updatePayment(Payment payment) {
        validatePayment(payment);
        boolean updated = repository.update(payment);
        if (updated) {
            if ("Completed".equalsIgnoreCase(payment.getStatus())) {
                updateBillingStatus(payment.getBillingId(), "Paid");
            } else if ("Refunded".equalsIgnoreCase(payment.getStatus())) {
                updateBillingStatus(payment.getBillingId(), "Unpaid");
            } else if ("Cancelled".equalsIgnoreCase(payment.getStatus())) {
                updateBillingStatus(payment.getBillingId(), "Unpaid");
            } else if ("Pending".equalsIgnoreCase(payment.getStatus())) {
                updateBillingStatus(payment.getBillingId(), "Partially Paid");
            }
            TelegramService.sendMessageAsync(
                "💳 Payment updated for billing ID " + payment.getBillingId() + 
                "\n Amount: $" + payment.getAmount() +
                "\n Method: " + payment.getPaymentMethod() +
                "\n Status: " + payment.getStatus()
            );
        }
        return updated;
    }
    public boolean cancelPayment(int paymentId) {
        // Note: Consider adding logic to fetch payment details before deletion
        // to properly update associated billing record
        boolean cancelled = repository.delete(paymentId);
        if (cancelled) {
            TelegramService.sendMessageAsync("❌ Payment cancelled: ID=" + paymentId);
        }
        return cancelled;
    }
    private void updateBillingStatus(int billingId, String newStatus) {
        try {
            List<Billing> billings = billingRepository.findAll();
            for (Billing billing : billings) {
                if (billing.getId() == billingId) {
                    billing.setStatus(newStatus);
                    billingRepository.update(billing);
                    break;
                }
            }
        } catch (Exception e) {
            System.out.println("PaymentService.updateBillingStatus error: " + e.getMessage());
        }
    }
    private void validatePayment(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment information is required.");
        }
        if (payment.getBillingId() <= 0) {
            throw new IllegalArgumentException("Billing selection is required.");
        }
        if (payment.getAmount() <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive.");
        }
        boolean billingExists = billingRepository.findAll().stream()
                .anyMatch(b -> b.getId() == payment.getBillingId());
        if (!billingExists) {
            throw new IllegalArgumentException("Selected billing record not found.");
        }
        payment.setPaymentMethod(normalize(payment.getPaymentMethod(), METHODS, "Cash", "Payment method must be Cash, Card, or Insurance."));
        payment.setStatus(normalize(payment.getStatus(), STATUSES, "Completed", "Payment status must be Completed, Pending, Refunded, or Cancelled."));
    }
    private String normalize(String value, Set<String> allowed, String defaultValue, String message) {
        String selected = value == null || value.isBlank() ? defaultValue : value.trim();
        for (String option : allowed) {
            if (option.equalsIgnoreCase(selected)) {
                return option;
            }
        }
        throw new IllegalArgumentException(message);
    }
}
