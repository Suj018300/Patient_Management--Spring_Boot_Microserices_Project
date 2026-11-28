package com.hm.hospital_service.repository;

import com.hm.hospital_service.entity.Nurse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NurseRepository extends JpaRepository<Nurse, UUID> {
    List<Nurse> findByBranch_BranchId(UUID branchId);
}
