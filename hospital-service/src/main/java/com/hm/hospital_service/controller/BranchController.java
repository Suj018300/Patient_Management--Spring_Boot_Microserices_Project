package com.hm.hospital_service.controller;

import com.hm.hospital_service.dto.BranchRequestDto;
import com.hm.hospital_service.dto.BranchResponseDto;
import com.hm.hospital_service.dto.BranchSummaryDto;
import com.hm.hospital_service.service.BranchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/branches")
@RequiredArgsConstructor
public class BranchController {
    private final BranchService branchService;

    @PostMapping
    public ResponseEntity<BranchResponseDto> create(@Valid @RequestBody BranchRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(branchService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<BranchResponseDto>> getAll() {
        return ResponseEntity.ok(branchService.getAll());
    }

    @GetMapping("/summaries")
    public ResponseEntity<List<BranchSummaryDto>> getAllSummaries() {
        return ResponseEntity.ok(branchService.getAllSummaries());
    }

    @GetMapping("/{branchId}")
    public ResponseEntity<BranchResponseDto> getById(@PathVariable UUID branchId) {
        return ResponseEntity.ok(branchService.getById(branchId));
    }

    @PutMapping("/{branchId}")
    public ResponseEntity<BranchResponseDto> update(@PathVariable UUID branchId,
                                                    @Valid @RequestBody BranchRequestDto request) {
        return ResponseEntity.ok(branchService.update(branchId, request));
    }

    @DeleteMapping("/{branchId}")
    public ResponseEntity<Void> softDelete(@PathVariable UUID branchId) {
        branchService.softDelete(branchId);
        return ResponseEntity.noContent().build();
    }
}
