package com.hm.hospital_service.service;

import com.hm.hospital_service.entity.Branch;
import com.hm.hospital_service.mapper.BranchMapper;
import com.hm.hospital_service.repository.BranchRepository;
import com.hm.hospital_service.repository.HospitalRepository;
import com.hm.hospital_service.service.impl.BranchServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BranchServiceImplTest {
    private BranchRepository branchRepository;
    private BranchServiceImpl service;

    @BeforeEach
    void setUp() {
        branchRepository = mock(BranchRepository.class);
        service = new BranchServiceImpl(branchRepository, mock(HospitalRepository.class), new BranchMapper(), mock(KafkaTemplate.class));
    }

    @Test
    void softDeleteMarksBranchDeletedAndSetsDeletedAt() {
        UUID branchId = UUID.randomUUID();
        Branch branch = new Branch();
        branch.setBranchId(branchId);
        when(branchRepository.findById(branchId)).thenReturn(Optional.of(branch));

        service.softDelete(branchId);

        assertTrue(branch.isDeleted());
        assertNotNull(branch.getDeletedAt());
        verify(branchRepository).save(branch);
    }

    @Test
    void getAllUsesRepositoryFilterAwareListQuery() {
        when(branchRepository.findAll()).thenReturn(java.util.List.of());

        service.getAll();

        verify(branchRepository).findAll();
        verify(branchRepository, never()).delete(any(Branch.class));
    }
}
