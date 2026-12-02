package com.hm.patient_service.mapper;

import com.hm.patient_service.dto.PatientRequestDto;
import com.hm.patient_service.dto.PatientResponseDto;
import com.hm.patient_service.entity.Patient;
import org.springframework.stereotype.Component;

@Component
public class PatientMapper {

    public PatientResponseDto toDto(Patient patient) {
        return new PatientResponseDto(
                patient.getId(),
                patient.getName(),
                patient.getEmail(),
                patient.getAddress(),
                patient.getDateOfBirth(),
                patient.getBranchId(),
                patient.getBranchName(),
                patient.getDoctorId(),
                patient.getNurseId(),
                patient.getAdmittedAt(),
                patient.getDischargedAt(),
                null
        );
    }

    public Patient toEntity(PatientRequestDto dto) {
        Patient patient = new Patient();
        patient.setName(dto.getName());
        patient.setEmail(dto.getEmail());
        patient.setAddress(dto.getAddress());
        patient.setDateOfBirth(dto.getDateOfBirth());
        patient.setBranchId(dto.getBranchId());
        patient.setBranchName(dto.getBranchName());
        patient.setDoctorId(dto.getDoctorId());
        patient.setNurseId(dto.getNurseId());
        return patient;
    }
}
