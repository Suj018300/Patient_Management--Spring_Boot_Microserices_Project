package com.hm.patient_service.service.impl;

import com.hm.patient_service.dto.MedicineRequestDto;
import com.hm.patient_service.dto.MedicineResponseDto;
import com.hm.patient_service.entity.Medicine;
import com.hm.patient_service.entity.Patient;
import com.hm.patient_service.exception.MedicineDoesNotExistException;
import com.hm.patient_service.exception.PatientDoesNotExistsException;
import com.hm.patient_service.mapper.MedicineMapper;
import com.hm.patient_service.repository.MedicineRepository;
import com.hm.patient_service.repository.PatientRepository;
import com.hm.patient_service.service.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MedicineServiceImpl implements MedicineService {

    private final MedicineRepository medicineRepository;
    private final PatientRepository patientRepository;
    private final MedicineMapper medicineMapper;

    @Override
    public MedicineResponseDto create(UUID patientId, MedicineRequestDto request) {
        Patient patient = patientRepository.findById(patientId).orElseThrow(() ->
                new PatientDoesNotExistsException("A patient with this id " + patientId + " does not exist."));
        return medicineMapper.toDto(medicineRepository.save(medicineMapper.toEntity(request, patient)));
    }

    @Override
    public List<MedicineResponseDto> getByPatientId(UUID patientId) {
        if (!patientRepository.existsById(patientId)) {
            throw new PatientDoesNotExistsException("A patient with this id " + patientId + " does not exist.");
        }
        return medicineRepository.findByPatientId(patientId).stream()
                .map(medicineMapper::toDto)
                .toList();
    }

    @Override
    public MedicineResponseDto getById(UUID medicineId) {
        return medicineMapper.toDto(findMedicine(medicineId));
    }

    @Override
    public MedicineResponseDto update(UUID medicineId, MedicineRequestDto request) {
        Medicine medicine = findMedicine(medicineId);
        medicine.setName(request.getName());
        medicine.setDosage(request.getDosage());
        medicine.setFrequency(request.getFrequency());
        medicine.setStartDate(request.getStartDate());
        medicine.setEndDate(request.getEndDate());
        medicine.setNotes(request.getNotes());
        return medicineMapper.toDto(medicineRepository.save(medicine));
    }

    @Override
    public void delete(UUID medicineId) {
        medicineRepository.delete(findMedicine(medicineId));
    }

    private Medicine findMedicine(UUID medicineId) {
        return medicineRepository.findById(medicineId).orElseThrow(() ->
                new MedicineDoesNotExistException("A medicine with this id " + medicineId + " does not exist."));
    }
}
