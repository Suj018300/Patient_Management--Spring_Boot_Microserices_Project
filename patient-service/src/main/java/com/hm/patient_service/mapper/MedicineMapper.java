package com.hm.patient_service.mapper;

import com.hm.patient_service.dto.MedicineRequestDto;
import com.hm.patient_service.dto.MedicineResponseDto;
import com.hm.patient_service.entity.Medicine;
import com.hm.patient_service.entity.Patient;
import org.springframework.stereotype.Component;

@Component
public class MedicineMapper {

    public Medicine toEntity(MedicineRequestDto dto, Patient patient) {
        Medicine medicine = new Medicine();
        medicine.setPatient(patient);
        medicine.setName(dto.getName());
        medicine.setDosage(dto.getDosage());
        medicine.setFrequency(dto.getFrequency());
        medicine.setStartDate(dto.getStartDate());
        medicine.setEndDate(dto.getEndDate());
        medicine.setNotes(dto.getNotes());
        return medicine;
    }

    public MedicineResponseDto toDto(Medicine medicine) {
        return new MedicineResponseDto(
                medicine.getMedicineId(),
                medicine.getPatient().getId(),
                medicine.getName(),
                medicine.getDosage(),
                medicine.getFrequency(),
                medicine.getStartDate(),
                medicine.getEndDate(),
                medicine.getNotes(),
                medicine.getCreatedAt(),
                medicine.getUpdatedAt()
        );
    }
}
