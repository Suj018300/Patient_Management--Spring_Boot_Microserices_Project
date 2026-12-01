package com.hm.billingservice.controller;

import com.hm.billingservice.dto.BillingRequestDto;
import com.hm.billingservice.dto.BillingResponseDto;
import com.hm.billingservice.dto.BillingUpdateRequestDto;
import com.hm.billingservice.service.BillingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/billing")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','STAFF')")
public class BillingController {

    private final BillingService billingService;

    @PostMapping
    public ResponseEntity<BillingResponseDto> create(@Valid @RequestBody BillingRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(billingService.create(request));
    }

    @GetMapping("/{billingId}")
    public ResponseEntity<BillingResponseDto> getById(@PathVariable UUID billingId) {
        return ResponseEntity.ok(billingService.getById(billingId));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<BillingResponseDto>> getByPatientId(@PathVariable UUID patientId) {
        return ResponseEntity.ok(billingService.getByPatientId(patientId));
    }

    @PutMapping("/{billingId}")
    public ResponseEntity<BillingResponseDto> update(@PathVariable UUID billingId,
                                                      @Valid @RequestBody BillingUpdateRequestDto request) {
        return ResponseEntity.ok(billingService.update(billingId, request));
    }

    @PatchMapping("/{billingId}/pay")
    public ResponseEntity<BillingResponseDto> markAsPaid(@PathVariable UUID billingId) {
        return ResponseEntity.ok(billingService.markAsPaid(billingId));
    }
}
