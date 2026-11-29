package com.hm.billingservice.repository;

import com.hm.billingservice.entity.Billing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
public interface BillingRepository extends JpaRepository<Billing, UUID> {
    List<Billing> findByPatientId(UUID patientId);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Billing b SET b.branchName = :branchName WHERE b.branchId = :branchId")
    int updateBranchNameByBranchId(@Param("branchId") UUID branchId,
                                   @Param("branchName") String branchName);
}
