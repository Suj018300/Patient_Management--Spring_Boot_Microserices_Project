package com.hm.analytics_service.repository;
import com.hm.analytics_service.entity.NurseWorkload;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface NurseWorkloadRepository extends JpaRepository<NurseWorkload,UUID> { List<NurseWorkload> findAllByBranchId(UUID branchId); }
