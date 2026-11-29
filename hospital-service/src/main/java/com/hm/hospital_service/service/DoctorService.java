package com.hm.hospital_service.service;

import com.hm.hospital_service.dto.DoctorRequestDto;
import com.hm.hospital_service.dto.DoctorResponseDto;
import com.hm.hospital_service.dto.DoctorSummaryDto;

import java.util.List;
import java.util.UUID;

public interface DoctorService {
    DoctorResponseDto create(DoctorRequestDto request);
    List<DoctorResponseDto> getAll();
    DoctorResponseDto getById(UUID id);
    DoctorResponseDto update(UUID id, DoctorRequestDto request);
    void delete(UUID id);
    List<DoctorResponseDto> getByBranchId(UUID branchId);
    List<DoctorSummaryDto> getSummariesByBranchId(UUID branchId);
}
