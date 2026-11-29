package com.hm.hospital_service.service;

import com.hm.hospital_service.dto.NurseRequestDto;
import com.hm.hospital_service.dto.NurseResponseDto;
import com.hm.hospital_service.dto.NurseSummaryDto;

import java.util.List;
import java.util.UUID;

public interface NurseService {
    NurseResponseDto create(NurseRequestDto request);
    List<NurseResponseDto> getAll();
    NurseResponseDto getById(UUID id);
    NurseResponseDto update(UUID id, NurseRequestDto request);
    void delete(UUID id);
    List<NurseResponseDto> getByBranchId(UUID branchId);
    List<NurseSummaryDto> getSummariesByBranchId(UUID branchId);
}
