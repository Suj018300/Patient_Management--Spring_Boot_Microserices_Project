package com.hm.analytics_service.dto;
import java.math.BigDecimal;
public record OverviewDto(long activePatientCount,long totalPatientsHandled,BigDecimal revenueCollected,BigDecimal pendingAmount,long doctorCount,long nurseCount,long totalBranches){}