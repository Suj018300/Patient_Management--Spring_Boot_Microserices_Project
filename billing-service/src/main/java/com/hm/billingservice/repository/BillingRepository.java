package com.hm.billingservice.repository;

import com.hm.billingservice.entity.Billing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BillingRepository extends JpaRepository<Billing, UUID> {
    List<Billing> findByPatientId(UUID patientId);
}
