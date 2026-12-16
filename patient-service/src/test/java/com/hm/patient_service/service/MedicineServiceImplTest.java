package com.hm.patient_service.service;

import com.hm.patient_service.dto.MedicineRequestDto;
import com.hm.patient_service.dto.MedicineResponseDto;
import com.hm.patient_service.entity.Medicine;
import com.hm.patient_service.entity.Patient;
import com.hm.patient_service.exception.MedicineDoesNotExistException;
import com.hm.patient_service.mapper.MedicineMapper;
import com.hm.patient_service.repository.MedicineRepository;
import com.hm.patient_service.repository.PatientRepository;
import com.hm.patient_service.service.impl.MedicineServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicineServiceImplTest {
    @Mock private MedicineRepository medicineRepository;
    @Mock private PatientRepository patientRepository;
    @Mock private MedicineMapper medicineMapper;
    @InjectMocks private MedicineServiceImpl service;

    private MedicineRequestDto request() {
        return new MedicineRequestDto("Aspirin", "100mg", "Daily",
                LocalDate.of(2025, 1, 1), null, "With food");
    }

    @Test void createLinksPatientAndSavesMedicine() {
        UUID patientId = UUID.randomUUID();
        Patient patient = new Patient();
        Medicine medicine = new Medicine();
        MedicineResponseDto response = new MedicineResponseDto();
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));
        when(medicineMapper.toEntity(request(), patient)).thenReturn(medicine);
        when(medicineRepository.save(medicine)).thenReturn(medicine);
        when(medicineMapper.toDto(medicine)).thenReturn(response);

        assertSame(response, service.create(patientId, request()));
    }

    @Test void getByPatientIdUsesExistingPatientAndRepositoryQuery() {
        UUID patientId = UUID.randomUUID();
        when(patientRepository.existsById(patientId)).thenReturn(true);
        when(medicineRepository.findByPatientId(patientId)).thenReturn(List.of());

        assertTrue(service.getByPatientId(patientId).isEmpty());
        verify(medicineRepository).findByPatientId(patientId);
    }

    @Test void getByIdReturnsMappedMedicine() {
        UUID medicineId = UUID.randomUUID();
        Medicine medicine = new Medicine();
        MedicineResponseDto response = new MedicineResponseDto();
        when(medicineRepository.findById(medicineId)).thenReturn(Optional.of(medicine));
        when(medicineMapper.toDto(medicine)).thenReturn(response);

        assertSame(response, service.getById(medicineId));
    }

    @Test void updateChangesMedicineFieldsAndSaves() {
        UUID medicineId = UUID.randomUUID();
        Medicine medicine = new Medicine();
        MedicineRequestDto request = request();
        when(medicineRepository.findById(medicineId)).thenReturn(Optional.of(medicine));
        when(medicineRepository.save(medicine)).thenReturn(medicine);
        when(medicineMapper.toDto(medicine)).thenReturn(new MedicineResponseDto());

        service.update(medicineId, request);

        assertEquals("Aspirin", medicine.getName());
        assertEquals("100mg", medicine.getDosage());
        assertEquals("Daily", medicine.getFrequency());
        verify(medicineRepository).save(medicine);
    }

    @Test void deleteRemovesExistingMedicine() {
        UUID medicineId = UUID.randomUUID();
        Medicine medicine = new Medicine();
        when(medicineRepository.findById(medicineId)).thenReturn(Optional.of(medicine));

        service.delete(medicineId);

        verify(medicineRepository).delete(medicine);
    }

    @Test void missingMedicineThrowsDomainException() {
        UUID medicineId = UUID.randomUUID();
        when(medicineRepository.findById(medicineId)).thenReturn(Optional.empty());

        assertThrows(MedicineDoesNotExistException.class, () -> service.getById(medicineId));
    }
}
