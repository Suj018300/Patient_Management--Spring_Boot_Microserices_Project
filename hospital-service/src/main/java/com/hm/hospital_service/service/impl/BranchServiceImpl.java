package com.hm.hospital_service.service.impl;

import com.hm.hospital_service.dto.BranchRequestDto;
import com.hm.hospital_service.dto.BranchResponseDto;
import com.hm.hospital_service.dto.BranchSummaryDto;
import com.hm.hospital_service.entity.Branch;
import com.hm.hospital_service.entity.Hospital;
import com.hm.hospital_service.exception.ResourceNotFoundException;
import com.hm.hospital_service.mapper.BranchMapper;
import com.hm.hospital_service.repository.BranchRepository;
import com.hm.hospital_service.repository.HospitalRepository;
import com.hm.hospital_service.service.BranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import com.hm.hospital_service.event.BranchCreatedEvent;
import com.hm.hospital_service.event.BranchUpdatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BranchServiceImpl implements BranchService {
    private final BranchRepository branchRepository;
    private final HospitalRepository hospitalRepository;
    private final BranchMapper branchMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    @CacheEvict(value = "branches", key = "'all'")
    public BranchResponseDto create(BranchRequestDto request) {
        Hospital hospital = hospitalRepository.findById(request.getHospitalId())
                .orElseThrow(() -> new ResourceNotFoundException("Hospital not found: " + request.getHospitalId()));
        Branch branch = new Branch();
        branch.setHospital(hospital);
        applyRequest(branch, request);
        Branch savedBranch = branchRepository.save(branch);

//      Kafka Event Send - Hospital_service
        BranchCreatedEvent event = new BranchCreatedEvent(
                UUID.randomUUID(),
                "BRANCH_CREATED",
                Instant.now(),
                savedBranch.getBranchId(),
                savedBranch.getBranchName());
        kafkaTemplate.send("hospital-service-events", savedBranch.getBranchId().toString(), event);

        return branchMapper.toDto(savedBranch);
    }

    @Override
    public List<BranchResponseDto> getAll() {
        return branchRepository.findAll().stream().map(branchMapper::toDto).toList();
    }

    @Override
    @Cacheable(value = "branches", key = "'all'")
    public List<BranchSummaryDto> getAllSummaries() {
        return branchRepository.findAll().stream()
                .map(branch -> new BranchSummaryDto(branch.getBranchId(), branch.getBranchName()))
                .toList();
    }

    @Override
    public BranchResponseDto getById(UUID id) {
        return branchMapper.toDto(findById(id));
    }

    @Override
    @CacheEvict(value = "branches", key = "'all'")
    public BranchResponseDto update(UUID id, BranchRequestDto request) {
        Branch branch = findById(id);
        String oldBranchName = branch.getBranchName();
        Hospital hospital = hospitalRepository.findById(request.getHospitalId())
                .orElseThrow(() -> new ResourceNotFoundException("Hospital not found: " + request.getHospitalId()));
        branch.setHospital(hospital);
        applyRequest(branch, request);
        Branch savedBranch = branchRepository.save(branch);
        if (!Objects.equals(oldBranchName, savedBranch.getBranchName())) {
//          Kafka Event Send - Hospital_service
            BranchUpdatedEvent event = new BranchUpdatedEvent(
                    UUID.randomUUID(),
                    "BRANCH_UPDATED",
                    Instant.now(),
                    savedBranch.getBranchId(),
                    savedBranch.getBranchName());
            kafkaTemplate.send("hospital-service-events", savedBranch.getBranchId().toString(), event);
        }
        return branchMapper.toDto(savedBranch);
    }

    @Override
    @CacheEvict(value = "branches", key = "'all'")
    public void softDelete(UUID id) {
        Branch branch = findById(id);
        branch.setDeleted(true);
        branch.setDeletedAt(Instant.now());
        branchRepository.save(branch);
    }

    private Branch findById(UUID id) {
        return branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + id));
    }

    private void applyRequest(Branch branch, BranchRequestDto request) {
        branch.setBranchName(request.getBranchName());
        branch.setAddress(request.getAddress());
        branch.setCity(request.getCity());
        branch.setState(request.getState());
        branch.setCountry(request.getCountry());
        branch.setPostalCode(request.getPostalCode());
        branch.setPhone(request.getPhone());
    }
}
