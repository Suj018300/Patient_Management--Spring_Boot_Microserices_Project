package com.hm.hospital_service.controller;

import com.hm.hospital_service.dto.NurseRequestDto;
import com.hm.hospital_service.dto.NurseResponseDto;
import com.hm.hospital_service.dto.NurseSummaryDto;
import com.hm.hospital_service.service.NurseService;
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
public class NurseController {
    private final NurseService nurseService;

    @PostMapping("/nurses")
    public ResponseEntity<NurseResponseDto> create(@Valid @RequestBody NurseRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(nurseService.create(request));
    }

    @GetMapping("/nurses")
    public ResponseEntity<List<NurseResponseDto>> getAll() {
        return ResponseEntity.ok(nurseService.getAll());
    }

    @GetMapping("/nurses/{nurseId}")
    public ResponseEntity<NurseResponseDto> getById(@PathVariable UUID nurseId) {
        return ResponseEntity.ok(nurseService.getById(nurseId));
    }

    @PutMapping("/nurses/{nurseId}")
    public ResponseEntity<NurseResponseDto> update(@PathVariable UUID nurseId,
                                                  @Valid @RequestBody NurseRequestDto request) {
        return ResponseEntity.ok(nurseService.update(nurseId, request));
    }

    @DeleteMapping("/nurses/{nurseId}")
    public ResponseEntity<Void> delete(@PathVariable UUID nurseId) {
        nurseService.delete(nurseId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/branches/{branchId}/nurses")
    public ResponseEntity<List<NurseResponseDto>> getByBranchId(@PathVariable UUID branchId) {
        return ResponseEntity.ok(nurseService.getByBranchId(branchId));
    }

    @GetMapping("/branches/{branchId}/nurses/summaries")
    public ResponseEntity<List<NurseSummaryDto>> getSummariesByBranchId(@PathVariable UUID branchId) {
        return ResponseEntity.ok(nurseService.getSummariesByBranchId(branchId));
    }
}
