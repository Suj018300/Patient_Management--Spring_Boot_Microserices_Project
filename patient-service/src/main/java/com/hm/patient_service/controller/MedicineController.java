package com.hm.patient_service.controller;

import com.hm.patient_service.dto.MedicineRequestDto;
import com.hm.patient_service.dto.MedicineResponseDto;
import com.hm.patient_service.service.MedicineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','STAFF')")
public class MedicineController {

    private final MedicineService medicineService;

    @PostMapping("/patients/{patientId}/medicines")
    public ResponseEntity<MedicineResponseDto> create(@PathVariable UUID patientId,
                                                       @Valid @RequestBody MedicineRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(medicineService.create(patientId, request));
    }

    @GetMapping("/patients/{patientId}/medicines")
    public ResponseEntity<List<MedicineResponseDto>> getByPatient(@PathVariable UUID patientId) {
        return ResponseEntity.ok(medicineService.getByPatientId(patientId));
    }

    @GetMapping("/medicines/{medicineId}")
    public ResponseEntity<MedicineResponseDto> getById(@PathVariable UUID medicineId) {
        return ResponseEntity.ok(medicineService.getById(medicineId));
    }

    @PutMapping("/medicines/{medicineId}")
    public ResponseEntity<MedicineResponseDto> update(@PathVariable UUID medicineId,
                                                       @Valid @RequestBody MedicineRequestDto request) {
        return ResponseEntity.ok(medicineService.update(medicineId, request));
    }

    @DeleteMapping("/medicines/{medicineId}")
    public ResponseEntity<Void> delete(@PathVariable UUID medicineId) {
        medicineService.delete(medicineId);
        return ResponseEntity.noContent().build();
    }
}
