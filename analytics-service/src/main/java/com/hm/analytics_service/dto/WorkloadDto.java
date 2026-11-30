package com.hm.analytics_service.dto;
import java.util.UUID;
public record WorkloadDto(UUID staffId,String staffName,UUID branchId,long activePatientCount,long totalPatientsHandled){}