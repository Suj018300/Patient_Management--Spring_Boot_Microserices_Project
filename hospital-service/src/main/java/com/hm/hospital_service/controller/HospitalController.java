package com.hm.hospital_service.controller;

import com.hm.hospital_service.dto.HospitalRequestDto;
import com.hm.hospital_service.dto.HospitalResponseDto;
import com.hm.hospital_service.service.HospitalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/hospitals")
@RequiredArgsConstructor
public class HospitalController {
    private final HospitalService hospitalService;

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<HospitalResponseDto> create(@Valid @RequestBody HospitalRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(hospitalService.create(request));
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @GetMapping
    public ResponseEntity<List<HospitalResponseDto>> getAll() {
        return ResponseEntity.ok(hospitalService.getAll());
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @GetMapping("/{hospitalId}")
    public ResponseEntity<HospitalResponseDto> getById(@PathVariable UUID hospitalId) {
        return ResponseEntity.ok(hospitalService.getById(hospitalId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{hospitalId}")
    public ResponseEntity<HospitalResponseDto> update(@PathVariable UUID hospitalId,
                                                     @Valid @RequestBody HospitalRequestDto request) {
        return ResponseEntity.ok(hospitalService.update(hospitalId, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{hospitalId}")
    public ResponseEntity<Void> delete(@PathVariable UUID hospitalId) {
        hospitalService.delete(hospitalId);
        return ResponseEntity.noContent().build();
    }
}
