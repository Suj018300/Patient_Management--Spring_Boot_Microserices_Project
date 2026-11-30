package com.hm.analytics_service.service;
import com.hm.analytics_service.dto.*;
import java.time.LocalDate; import java.util.List; import java.util.UUID;
public interface AnalyticsQueryService {
 OverviewDto overview(); List<BranchSummaryDto> branches(); List<BranchDailyStatsDto> trends(UUID branchId,LocalDate from,LocalDate to);
 List<WorkloadDto> doctorWorkload(); List<WorkloadDto> nurseWorkload(); BillingHealthDto billingHealth(UUID branchId,LocalDate from,LocalDate to); LengthOfStayDto lengthOfStay(UUID branchId,LocalDate from,LocalDate to);
}
