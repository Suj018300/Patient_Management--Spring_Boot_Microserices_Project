package com.hm.analytics_service.repository;
import com.hm.analytics_service.entity.DoctorWorkload;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface DoctorWorkloadRepository extends JpaRepository<DoctorWorkload,UUID> { List<DoctorWorkload> findAllByBranchId(UUID branchId); }
