package com.hm.hospital_service.service;

import com.hm.hospital_service.dto.HospitalRequestDto;
import com.hm.hospital_service.dto.HospitalResponseDto;

import java.util.List;
import java.util.UUID;

public interface HospitalService {
    HospitalResponseDto create(HospitalRequestDto request);
    List<HospitalResponseDto> getAll();
    HospitalResponseDto getById(UUID id);
    HospitalResponseDto update(UUID id, HospitalRequestDto request);
    void delete(UUID id);
}
