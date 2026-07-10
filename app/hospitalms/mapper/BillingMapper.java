package hospitalms.mapper;

import hospitalms.dto.BillingDTO;
import hospitalms.model.Billing;
public class BillingMapper {
    public static BillingDTO toDto(Billing billing) {
        BillingDTO dto = new BillingDTO();
        dto.setId(billing.getId());
        dto.setPatientId(billing.getPatientId());
        dto.setDoctorId(billing.getDoctorId());
        dto.setService(billing.getService());
        dto.setAmount(billing.getAmount());
        dto.setDate(billing.getDate());
        dto.setStatus(billing.getStatus());
        return dto;
    }

    public static Billing toEntity(BillingDTO dto) {
        Billing billing = new Billing();
        billing.setId(dto.getId());
        billing.setPatientId(dto.getPatientId());
        billing.setDoctorId(dto.getDoctorId());
        billing.setService(dto.getService());
        billing.setAmount(dto.getAmount());
        billing.setDate(dto.getDate());
        billing.setStatus(dto.getStatus());
        return billing;
    }
}
