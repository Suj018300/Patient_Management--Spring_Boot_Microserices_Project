package com.hm.billingservice.dto;

import com.hm.billingservice.entity.BillingStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillingResponseDto {

    private UUID billingId;
    private UUID patientId;
    private UUID branchId;
    private String branchName;
    private BigDecimal consultationFee;
    private BigDecimal roomCharges;
    private BigDecimal medicineCharges;
    private BigDecimal otherCharges;
    private BigDecimal totalFees;
    private BillingStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
