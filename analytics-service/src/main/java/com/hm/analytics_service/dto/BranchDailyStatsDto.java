package com.hm.analytics_service.dto;
import java.math.BigDecimal; import java.time.LocalDate; import java.util.UUID;
public record BranchDailyStatsDto(UUID branchId,LocalDate statDate,long patientsAdmitted,long patientsDischarged,BigDecimal revenueCollected){}