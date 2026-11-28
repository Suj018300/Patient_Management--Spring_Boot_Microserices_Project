package com.hm.billingservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillingRequestDto {

    @NotNull(message = "Patient id is required")
    private UUID patientId;

    @DecimalMin(value = "0.0", inclusive = true, message = "Consultation fee cannot be negative")
    private BigDecimal consultationFee;

    @DecimalMin(value = "0.0", inclusive = true, message = "Room charges cannot be negative")
    private BigDecimal roomCharges;

    @DecimalMin(value = "0.0", inclusive = true, message = "Medicine charges cannot be negative")
    private BigDecimal medicineCharges;

    @DecimalMin(value = "0.0", inclusive = true, message = "Other charges cannot be negative")
    private BigDecimal otherCharges;
}
