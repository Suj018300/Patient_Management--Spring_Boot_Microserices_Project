package com.hm.billingservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillingUpdateRequestDto {

    @NotNull(message = "Consultation fee is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Consultation fee cannot be negative")
    private BigDecimal consultationFee;

    @NotNull(message = "Room charges is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Room charges cannot be negative")
    private BigDecimal roomCharges;

    @NotNull(message = "Medicine charges is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Medicine charges cannot be negative")
    private BigDecimal medicineCharges;

    @NotNull(message = "Other charges is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Other charges cannot be negative")
    private BigDecimal otherCharges;
}
