package com.hm.patient_service.repository;

import com.hm.patient_service.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, UUID id);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Patient p SET p.branchName = :branchName WHERE p.branchId = :branchId")
    int updateBranchNameByBranchId(@Param("branchId") UUID branchId,
                                   @Param("branchName") String branchName);

//        findById and exitsByID already exits in Jpa-Repository
//    Patient findById(String id);
//    boolean idExits(UUID id);
}
