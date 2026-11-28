package com.hm.patient_service.service;

import com.hm.patient_service.dto.MedicineRequestDto;
import com.hm.patient_service.dto.MedicineResponseDto;

import java.util.List;
import java.util.UUID;

public interface MedicineService {
    MedicineResponseDto create(UUID patientId, MedicineRequestDto request);
    List<MedicineResponseDto> getByPatientId(UUID patientId);
    MedicineResponseDto getById(UUID medicineId);
    MedicineResponseDto update(UUID medicineId, MedicineRequestDto request);
    void delete(UUID medicineId);
}
