package com.hm.hospital_service.service.impl;

import com.hm.hospital_service.dto.BranchRequestDto;
import com.hm.hospital_service.dto.BranchResponseDto;
import com.hm.hospital_service.entity.Branch;
import com.hm.hospital_service.entity.Hospital;
import com.hm.hospital_service.exception.ResourceNotFoundException;
import com.hm.hospital_service.mapper.BranchMapper;
import com.hm.hospital_service.repository.BranchRepository;
import com.hm.hospital_service.repository.HospitalRepository;
import com.hm.hospital_service.service.BranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BranchServiceImpl implements BranchService {
    private final BranchRepository branchRepository;
    private final HospitalRepository hospitalRepository;
    private final BranchMapper branchMapper;

    @Override
    public BranchResponseDto create(BranchRequestDto request) {
        Hospital hospital = hospitalRepository.findById(request.getHospitalId())
                .orElseThrow(() -> new ResourceNotFoundException("Hospital not found: " + request.getHospitalId()));
        Branch branch = new Branch();
        branch.setHospital(hospital);
        applyRequest(branch, request);
        return branchMapper.toDto(branchRepository.save(branch));
    }

    @Override
    public List<BranchResponseDto> getAll() {
        return branchRepository.findAll().stream().map(branchMapper::toDto).toList();
    }

    @Override
    public BranchResponseDto getById(UUID id) {
        return branchMapper.toDto(findById(id));
    }

    @Override
    public BranchResponseDto update(UUID id, BranchRequestDto request) {
        Branch branch = findById(id);
        Hospital hospital = hospitalRepository.findById(request.getHospitalId())
                .orElseThrow(() -> new ResourceNotFoundException("Hospital not found: " + request.getHospitalId()));
        branch.setHospital(hospital);
        applyRequest(branch, request);
        return branchMapper.toDto(branchRepository.save(branch));
    }

    @Override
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
