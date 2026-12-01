package com.hm.analytics_service.controller;

import com.hm.analytics_service.dto.*;
import com.hm.analytics_service.service.AnalyticsQueryService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/analytics")
@PreAuthorize("hasRole('ADMIN')")
public class AnalyticsController {
 private final AnalyticsQueryService service;
 public AnalyticsController(AnalyticsQueryService service){this.service=service;}
 @GetMapping("/overview") public OverviewDto overview(){return service.overview();}
 @GetMapping("/branches") public List<BranchSummaryDto> branches(){return service.branches();}
 @GetMapping("/branches/{branchId}/trends") public List<BranchDailyStatsDto> trends(@PathVariable UUID branchId,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to){return service.trends(branchId,from,to);}
 @GetMapping("/doctors/workload") public List<WorkloadDto> doctors(){return service.doctorWorkload();}
 @GetMapping("/nurses/workload") public List<WorkloadDto> nurses(){return service.nurseWorkload();}
 @GetMapping("/billing/health") public BillingHealthDto billing(@RequestParam UUID branchId,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to){return service.billingHealth(branchId,from,to);}
 @GetMapping("/branches/{branchId}/length-of-stay") public LengthOfStayDto lengthOfStay(@PathVariable UUID branchId,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to){return service.lengthOfStay(branchId,from,to);}
}
