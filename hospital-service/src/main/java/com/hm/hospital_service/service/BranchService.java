package com.hm.hospital_service.service;

import com.hm.hospital_service.dto.BranchRequestDto;
import com.hm.hospital_service.dto.BranchResponseDto;

import java.util.List;
import java.util.UUID;

public interface BranchService {
    BranchResponseDto create(BranchRequestDto request);
    List<BranchResponseDto> getAll();
    BranchResponseDto getById(UUID id);
    BranchResponseDto update(UUID id, BranchRequestDto request);
    void softDelete(UUID id);
}
