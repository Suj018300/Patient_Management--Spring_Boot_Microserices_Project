package com.hm.analytics_service.service.impl;

import com.hm.analytics_service.dto.*;
import com.hm.analytics_service.repository.*;
import com.hm.analytics_service.service.AnalyticsQueryService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
public class AnalyticsQueryServiceImpl implements AnalyticsQueryService {
 private final BranchSummaryRepository branches; private final BranchDailyStatsRepository branchDaily; private final DoctorWorkloadRepository doctors; private final NurseWorkloadRepository nurses; private final BillingDailyStatsRepository billing; private final LengthOfStayRecordRepository stays;
 public AnalyticsQueryServiceImpl(BranchSummaryRepository branches,BranchDailyStatsRepository branchDaily,DoctorWorkloadRepository doctors,NurseWorkloadRepository nurses,BillingDailyStatsRepository billing,LengthOfStayRecordRepository stays){this.branches=branches;this.branchDaily=branchDaily;this.doctors=doctors;this.nurses=nurses;this.billing=billing;this.stays=stays;}
 public OverviewDto overview(){return new OverviewDto(branches.sumActivePatients(),branches.sumPatientsHandled(),branches.sumRevenue(),branches.sumPending(),branches.sumDoctors(),branches.sumNurses(),branches.countBranches());}
 public List<BranchSummaryDto> branches(){return branches.findAll().stream().map(b->new BranchSummaryDto(b.getBranchId(),b.getBranchName(),b.getDoctorCount(),b.getNurseCount(),b.getActivePatientCount(),b.getTotalPatientsHandled(),b.getRevenueCollected(),b.getPendingAmount())).toList();}
 public List<BranchDailyStatsDto> trends(UUID branchId,LocalDate from,LocalDate to){return branchDaily.findRange(branchId,from,to).stream().map(s->new BranchDailyStatsDto(s.getId().getBranchId(),s.getId().getStatDate(),s.getPatientsAdmitted(),s.getPatientsDischarged(),s.getRevenueCollected())).toList();}
 public List<WorkloadDto> doctorWorkload(){return doctors.findAll().stream().map(d->new WorkloadDto(d.getDoctorId(),d.getDoctorName(),d.getBranchId(),d.getActivePatientCount(),d.getTotalPatientsHandled())).toList();}
 public List<WorkloadDto> nurseWorkload(){return nurses.findAll().stream().map(n->new WorkloadDto(n.getNurseId(),n.getNurseName(),n.getBranchId(),n.getActivePatientCount(),n.getTotalPatientsHandled())).toList();}
 public BillingHealthDto billingHealth(UUID branchId,LocalDate from,LocalDate to){Object[] x=billing.aggregate(branchId,from,to);return new BillingHealthDto(((Number)x[0]).longValue(),((Number)x[1]).longValue(),(BigDecimal)x[2],(BigDecimal)x[3]);}
 public LengthOfStayDto lengthOfStay(UUID branchId,LocalDate from,LocalDate to){Instant start=from.atStartOfDay().toInstant(ZoneOffset.UTC);Instant end=to.atTime(LocalTime.MAX).toInstant(ZoneOffset.UTC);return new LengthOfStayDto(stays.average(branchId,start,end));}
}
