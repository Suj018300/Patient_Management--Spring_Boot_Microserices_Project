package com.hm.patient_service.service;


import com.hm.patient_service.dto.PatientRequestDto;
import com.hm.patient_service.dto.PatientResponseDto;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public interface PatientService {

    List<PatientResponseDto> getPatients();

    PatientResponseDto createPatient(PatientRequestDto patientRequestDto);

    PatientResponseDto getPatientById(UUID id);

    PatientResponseDto updatePatient(UUID id, PatientRequestDto patientRequestDto);

    PatientResponseDto dischargePatient(UUID id);

    void deletePatient(UUID id);

}