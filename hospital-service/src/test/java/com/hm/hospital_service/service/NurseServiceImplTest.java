package com.hm.hospital_service.service;

import com.hm.hospital_service.dto.NurseRequestDto;
import com.hm.hospital_service.dto.NurseResponseDto;
import com.hm.hospital_service.entity.Branch;
import com.hm.hospital_service.entity.Nurse;
import com.hm.hospital_service.mapper.NurseMapper;
import com.hm.hospital_service.repository.BranchRepository;
import com.hm.hospital_service.repository.NurseRepository;
import com.hm.hospital_service.service.impl.NurseServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NurseServiceImplTest {
    @Mock
    private NurseRepository nurseRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private NurseMapper nurseMapper;

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private NurseServiceImpl service;

    @Test
    void createAssignsBranchSavesNurseAndPublishesRegistration() {
        UUID branchId = UUID.randomUUID();
        UUID nurseId = UUID.randomUUID();
        Branch branch = branch(branchId);
        NurseRequestDto request = new NurseRequestDto(branchId, "Nurse Kim", "kim@example.com", "555");
        NurseResponseDto response = new NurseResponseDto();
        when(branchRepository.findById(branchId)).thenReturn(Optional.of(branch));
        when(nurseRepository.save(any(Nurse.class))).thenAnswer(invocation -> {
            Nurse saved = invocation.getArgument(0);
            saved.setNurseId(nurseId);
            return saved;
        });
        when(nurseMapper.toDto(any(Nurse.class))).thenReturn(response);

        assertSame(response, service.create(request));

        verify(nurseRepository).save(argThat(saved -> saved.getBranch() == branch
                && "Nurse Kim".equals(saved.getName())));
        verify(kafkaTemplate).send(eq("hospital-service-events"), eq(nurseId.toString()), any());
    }

    @Test
    void updateReassignsBranchAndEvictsAllBranchCaches() {
        UUID nurseId = UUID.randomUUID();
        Branch oldBranch = branch(UUID.randomUUID());
        Branch newBranch = branch(UUID.randomUUID());
        Nurse nurse = new Nurse();
        nurse.setBranch(oldBranch);
        NurseRequestDto request = new NurseRequestDto(newBranch.getBranchId(), "Nurse Kim",
                "kim@example.com", "555");
        NurseResponseDto response = new NurseResponseDto();
        when(nurseRepository.findById(nurseId)).thenReturn(Optional.of(nurse));
        when(branchRepository.findById(newBranch.getBranchId())).thenReturn(Optional.of(newBranch));
        when(nurseRepository.save(nurse)).thenReturn(nurse);
        when(nurseMapper.toDto(nurse)).thenReturn(response);

        assertSame(response, service.update(nurseId, request));

        assertSame(newBranch, nurse.getBranch());
        assertEquals("Nurse Kim", nurse.getName());
        verify(nurseRepository).save(nurse);
        assertAllBranchCacheEviction("update", UUID.class, NurseRequestDto.class);
    }

    @Test
    void deleteRemovesNurseAndEvictsAllBranchCaches() {
        UUID nurseId = UUID.randomUUID();
        Nurse nurse = new Nurse();
        when(nurseRepository.findById(nurseId)).thenReturn(Optional.of(nurse));

        service.delete(nurseId);

        verify(nurseRepository).delete(nurse);
        assertAllBranchCacheEviction("delete", UUID.class);
    }

    private void assertAllBranchCacheEviction(String methodName, Class<?>... parameterTypes) {
        try {
            CacheEvict cacheEvict = NurseServiceImpl.class.getMethod(methodName, parameterTypes)
                    .getAnnotation(CacheEvict.class);
            assertNotNull(cacheEvict);
            assertEquals("nursesByBranch", cacheEvict.value()[0]);
            org.junit.jupiter.api.Assertions.assertTrue(cacheEvict.allEntries());
        } catch (NoSuchMethodException exception) {
            throw new AssertionError(exception);
        }
    }

    private Branch branch(UUID id) {
        Branch branch = new Branch();
        branch.setBranchId(id);
        return branch;
    }
}
