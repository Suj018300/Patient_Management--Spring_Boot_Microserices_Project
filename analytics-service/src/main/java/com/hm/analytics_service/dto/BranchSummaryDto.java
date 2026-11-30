package com.hm.analytics_service.dto;
import java.math.BigDecimal; import java.util.UUID;
public record BranchSummaryDto(UUID branchId,String branchName,long doctorCount,long nurseCount,long activePatientCount,long totalPatientsHandled,BigDecimal revenueCollected,BigDecimal pendingAmount){}