package com.hm.hospital_service.service.impl;

import com.hm.hospital_service.dto.DoctorRequestDto;
import com.hm.hospital_service.dto.DoctorResponseDto;
import com.hm.hospital_service.dto.DoctorSummaryDto;
import com.hm.hospital_service.entity.Branch;
import com.hm.hospital_service.entity.Doctor;
import com.hm.hospital_service.exception.ResourceNotFoundException;
import com.hm.hospital_service.mapper.DoctorMapper;
import com.hm.hospital_service.repository.BranchRepository;
import com.hm.hospital_service.repository.DoctorRepository;
import com.hm.hospital_service.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import com.hm.hospital_service.event.DoctorRegisteredEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {
    private final DoctorRepository doctorRepository;
    private final BranchRepository branchRepository;
    private final DoctorMapper doctorMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    @CacheEvict(value = "doctorsByBranch", key = "#request.branchId")
    public DoctorResponseDto create(DoctorRequestDto request) {
        Branch branch = findBranch(request.getBranchId());
        Doctor doctor = new Doctor();
        doctor.setBranch(branch);
        applyRequest(doctor, request);
        Doctor savedDoctor = doctorRepository.save(doctor);
        DoctorRegisteredEvent event = new DoctorRegisteredEvent(
//                Kafka Event Send - Hospital_service
                UUID.randomUUID(),
                "DOCTOR_REGISTERED",
                Instant.now(),
                savedDoctor.getDoctorId(),
                savedDoctor.getName(),
                savedDoctor.getBranch().getBranchId(),
                savedDoctor.getBranch().getBranchName());
        kafkaTemplate.send("hospital-service-events", savedDoctor.getDoctorId().toString(), event);
        return doctorMapper.toDto(savedDoctor);
    }

    @Override
    public List<DoctorResponseDto> getAll() {
        return doctorRepository.findAll().stream().map(doctorMapper::toDto).toList();
    }

    @Override
    public DoctorResponseDto getById(UUID id) {
        return doctorMapper.toDto(findById(id));
    }

    @Override
    @CacheEvict(value = "doctorsByBranch", allEntries = true)
    public DoctorResponseDto update(UUID id, DoctorRequestDto request) {
        Doctor doctor = findById(id);
        doctor.setBranch(findBranch(request.getBranchId()));
        applyRequest(doctor, request);
        return doctorMapper.toDto(doctorRepository.save(doctor));
    }

    @Override
    @CacheEvict(value = "doctorsByBranch", allEntries = true)
    public void delete(UUID id) {
        doctorRepository.delete(findById(id));
    }

    @Override
    public List<DoctorResponseDto> getByBranchId(UUID branchId) {
        findBranch(branchId);
        return doctorRepository.findByBranch_BranchId(branchId).stream().map(doctorMapper::toDto).toList();
    }

    @Override
    @Cacheable(value = "doctorsByBranch", key = "#branchId")
    public List<DoctorSummaryDto> getSummariesByBranchId(UUID branchId) {
        findBranch(branchId);
        return doctorRepository.findByBranch_BranchId(branchId).stream()
                .map(doctor -> new DoctorSummaryDto(doctor.getDoctorId(), doctor.getName()))
                .toList();
    }

    private Doctor findById(UUID id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + id));
    }

    private Branch findBranch(UUID id) {
        return branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + id));
    }

    private void applyRequest(Doctor doctor, DoctorRequestDto request) {
        doctor.setName(request.getName());
        doctor.setSpecialization(request.getSpecialization());
        doctor.setEmail(request.getEmail());
        doctor.setPhone(request.getPhone());
    }
}
