package com.hm.analytics_service.repository;
import com.hm.analytics_service.entity.PatientAdmission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface PatientAdmissionRepository extends JpaRepository<PatientAdmission,UUID> {}
