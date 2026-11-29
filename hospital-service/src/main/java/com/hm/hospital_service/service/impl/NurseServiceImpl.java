package com.hm.hospital_service.service.impl;

import com.hm.hospital_service.dto.NurseRequestDto;
import com.hm.hospital_service.dto.NurseResponseDto;
import com.hm.hospital_service.dto.NurseSummaryDto;
import com.hm.hospital_service.entity.Branch;
import com.hm.hospital_service.entity.Nurse;
import com.hm.hospital_service.exception.ResourceNotFoundException;
import com.hm.hospital_service.mapper.NurseMapper;
import com.hm.hospital_service.repository.BranchRepository;
import com.hm.hospital_service.repository.NurseRepository;
import com.hm.hospital_service.service.NurseService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import com.hm.hospital_service.event.NurseRegisteredEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NurseServiceImpl implements NurseService {
    private final NurseRepository nurseRepository;
    private final BranchRepository branchRepository;
    private final NurseMapper nurseMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    @CacheEvict(value = "nursesByBranch", key = "#request.branchId")
    public NurseResponseDto create(NurseRequestDto request) {
        Branch branch = findBranch(request.getBranchId());
        Nurse nurse = new Nurse();
        nurse.setBranch(branch);
        applyRequest(nurse, request);
        Nurse savedNurse = nurseRepository.save(nurse);
        NurseRegisteredEvent event = new NurseRegisteredEvent(
                UUID.randomUUID(),
                "NURSE_REGISTERED",
                Instant.now(),
                savedNurse.getNurseId(),
                savedNurse.getName(),
                savedNurse.getBranch().getBranchId(),
                savedNurse.getBranch().getBranchName());
        kafkaTemplate.send("hospital-service-events", savedNurse.getNurseId().toString(), event);
        return nurseMapper.toDto(savedNurse);
    }

    @Override
    public List<NurseResponseDto> getAll() {
        return nurseRepository.findAll().stream().map(nurseMapper::toDto).toList();
    }

    @Override
    public NurseResponseDto getById(UUID id) {
        return nurseMapper.toDto(findById(id));
    }

    @Override
    @CacheEvict(value = "nursesByBranch", allEntries = true)
    public NurseResponseDto update(UUID id, NurseRequestDto request) {
        Nurse nurse = findById(id);
        nurse.setBranch(findBranch(request.getBranchId()));
        applyRequest(nurse, request);
        return nurseMapper.toDto(nurseRepository.save(nurse));
    }

    @Override
    @CacheEvict(value = "nursesByBranch", allEntries = true)
    public void delete(UUID id) {
        nurseRepository.delete(findById(id));
    }

    @Override
    public List<NurseResponseDto> getByBranchId(UUID branchId) {
        findBranch(branchId);
        return nurseRepository.findByBranch_BranchId(branchId).stream().map(nurseMapper::toDto).toList();
    }

    @Override
    @Cacheable(value = "nursesByBranch", key = "#branchId")
    public List<NurseSummaryDto> getSummariesByBranchId(UUID branchId) {
        findBranch(branchId);
        return nurseRepository.findByBranch_BranchId(branchId).stream()
                .map(nurse -> new NurseSummaryDto(nurse.getNurseId(), nurse.getName()))
                .toList();
    }

    private Nurse findById(UUID id) {
        return nurseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nurse not found: " + id));
    }

    private Branch findBranch(UUID id) {
        return branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + id));
    }

    private void applyRequest(Nurse nurse, NurseRequestDto request) {
        nurse.setName(request.getName());
        nurse.setEmail(request.getEmail());
        nurse.setPhone(request.getPhone());
    }
}
