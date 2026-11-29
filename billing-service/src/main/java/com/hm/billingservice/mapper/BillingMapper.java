package com.hm.billingservice.mapper;

import com.hm.billingservice.dto.BillingResponseDto;
import com.hm.billingservice.entity.Billing;
import org.springframework.stereotype.Component;

@Component
public class BillingMapper {

    public BillingResponseDto toDto(Billing billing) {
        return new BillingResponseDto(
                billing.getBillingId(),
                billing.getPatientId(),
                billing.getBranchId(),
                billing.getBranchName(),
                billing.getConsultationFee(),
                billing.getRoomCharges(),
                billing.getMedicineCharges(),
                billing.getOtherCharges(),
                billing.getTotalFees(),
                billing.getStatus(),
                billing.getCreatedAt(),
                billing.getUpdatedAt()
        );
    }
}
