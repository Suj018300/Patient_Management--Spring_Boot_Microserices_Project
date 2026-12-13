package com.hm.hospital_service.service;

import com.hm.hospital_service.dto.DoctorRequestDto;
import com.hm.hospital_service.dto.DoctorResponseDto;
import com.hm.hospital_service.entity.Branch;
import com.hm.hospital_service.entity.Doctor;
import com.hm.hospital_service.mapper.DoctorMapper;
import com.hm.hospital_service.repository.BranchRepository;
import com.hm.hospital_service.repository.DoctorRepository;
import com.hm.hospital_service.service.impl.DoctorServiceImpl;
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
class DoctorServiceImplTest {
    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private DoctorMapper doctorMapper;

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private DoctorServiceImpl service;

    @Test
    void createAssignsBranchSavesDoctorAndPublishesRegistration() {
        UUID branchId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();
        Branch branch = branch(branchId, "North");
        DoctorRequestDto request = new DoctorRequestDto(branchId, "Dr. Lee", "Cardiology",
                "lee@example.com", "555");
        Doctor doctor = new Doctor();
        DoctorResponseDto response = new DoctorResponseDto();
        when(branchRepository.findById(branchId)).thenReturn(Optional.of(branch));
        when(doctorRepository.save(any(Doctor.class))).thenAnswer(invocation -> {
            Doctor saved = invocation.getArgument(0);
            saved.setDoctorId(doctorId);
            return saved;
        });
        when(doctorMapper.toDto(any(Doctor.class))).thenReturn(response);

        assertSame(response, service.create(request));

        verify(doctorRepository).save(argThat(saved -> saved.getBranch() == branch
                && "Dr. Lee".equals(saved.getName())
                && "Cardiology".equals(saved.getSpecialization())));
        verify(kafkaTemplate).send(eq("hospital-service-events"), eq(doctorId.toString()), any());
    }

    @Test
    void updateReassignsBranchAndEvictsAllBranchCaches() {
        UUID doctorId = UUID.randomUUID();
        Branch oldBranch = branch(UUID.randomUUID(), "Old");
        Branch newBranch = branch(UUID.randomUUID(), "New");
        Doctor doctor = new Doctor();
        doctor.setBranch(oldBranch);
        DoctorRequestDto request = new DoctorRequestDto(newBranch.getBranchId(), "Dr. Lee", "Neurology",
                "lee@example.com", "555");
        DoctorResponseDto response = new DoctorResponseDto();
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(branchRepository.findById(newBranch.getBranchId())).thenReturn(Optional.of(newBranch));
        when(doctorRepository.save(doctor)).thenReturn(doctor);
        when(doctorMapper.toDto(doctor)).thenReturn(response);

        assertSame(response, service.update(doctorId, request));

        assertSame(newBranch, doctor.getBranch());
        assertEquals("Neurology", doctor.getSpecialization());
        verify(doctorRepository).save(doctor);
        assertAllBranchCacheEviction("update", UUID.class, DoctorRequestDto.class);
    }

    @Test
    void deleteRemovesDoctorAndEvictsAllBranchCaches() {
        UUID doctorId = UUID.randomUUID();
        Doctor doctor = new Doctor();
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));

        service.delete(doctorId);

        verify(doctorRepository).delete(doctor);
        assertAllBranchCacheEviction("delete", UUID.class);
    }

    private void assertAllBranchCacheEviction(String methodName, Class<?>... parameterTypes) {
        try {
            CacheEvict cacheEvict = DoctorServiceImpl.class.getMethod(methodName, parameterTypes)
                    .getAnnotation(CacheEvict.class);
            assertNotNull(cacheEvict);
            assertEquals("doctorsByBranch", cacheEvict.value()[0]);
            org.junit.jupiter.api.Assertions.assertTrue(cacheEvict.allEntries());
        } catch (NoSuchMethodException exception) {
            throw new AssertionError(exception);
        }
    }

    private Branch branch(UUID id, String name) {
        Branch branch = new Branch();
        branch.setBranchId(id);
        branch.setBranchName(name);
        return branch;
    }
}
