package com.hm.analytics_service.repository;

import com.hm.analytics_service.entity.BranchSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface BranchSummaryRepository extends JpaRepository<BranchSummary, UUID> {
    @Query("select coalesce(sum(b.activePatientCount),0) from BranchSummary b") long sumActivePatients();
    @Query("select coalesce(sum(b.totalPatientsHandled),0) from BranchSummary b") long sumPatientsHandled();
    @Query("select coalesce(sum(b.revenueCollected),0) from BranchSummary b") java.math.BigDecimal sumRevenue();
    @Query("select coalesce(sum(b.pendingAmount),0) from BranchSummary b") java.math.BigDecimal sumPending();
    @Query("select coalesce(sum(b.doctorCount),0) from BranchSummary b") long sumDoctors();
    @Query("select coalesce(sum(b.nurseCount),0) from BranchSummary b") long sumNurses();
    @Query("select count(b) from BranchSummary b") long countBranches();
}
