package com.hm.hospital_service.controller;

import com.hm.hospital_service.dto.DoctorRequestDto;
import com.hm.hospital_service.dto.DoctorResponseDto;
import com.hm.hospital_service.dto.DoctorSummaryDto;
import com.hm.hospital_service.service.DoctorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','STAFF')")
public class DoctorController {
    private final DoctorService doctorService;

    @PostMapping("/doctors")
    public ResponseEntity<DoctorResponseDto> create(@Valid @RequestBody DoctorRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(doctorService.create(request));
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<DoctorResponseDto>> getAll() {
        return ResponseEntity.ok(doctorService.getAll());
    }

    @GetMapping("/doctors/{doctorId}")
    public ResponseEntity<DoctorResponseDto> getById(@PathVariable UUID doctorId) {
        return ResponseEntity.ok(doctorService.getById(doctorId));
    }

    @PutMapping("/doctors/{doctorId}")
    public ResponseEntity<DoctorResponseDto> update(@PathVariable UUID doctorId,
                                                    @Valid @RequestBody DoctorRequestDto request) {
        return ResponseEntity.ok(doctorService.update(doctorId, request));
    }

    @DeleteMapping("/doctors/{doctorId}")
    public ResponseEntity<Void> delete(@PathVariable UUID doctorId) {
        doctorService.delete(doctorId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/branches/{branchId}/doctors")
    public ResponseEntity<List<DoctorResponseDto>> getByBranchId(@PathVariable UUID branchId) {
        return ResponseEntity.ok(doctorService.getByBranchId(branchId));
    }

    @GetMapping("/branches/{branchId}/doctors/summaries")
    public ResponseEntity<List<DoctorSummaryDto>> getSummariesByBranchId(@PathVariable UUID branchId) {
        return ResponseEntity.ok(doctorService.getSummariesByBranchId(branchId));
    }
}
