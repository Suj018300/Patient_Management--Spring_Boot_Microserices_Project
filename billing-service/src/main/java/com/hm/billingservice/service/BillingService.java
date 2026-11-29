package com.hm.billingservice.service;

import com.hm.billingservice.dto.BillingRequestDto;
import com.hm.billingservice.dto.BillingResponseDto;
import com.hm.billingservice.dto.BillingUpdateRequestDto;

import java.util.List;
import java.util.UUID;

public interface BillingService {
    BillingResponseDto create(UUID patientId);
    BillingResponseDto create(UUID patientId, UUID branchId, String branchName);
    BillingResponseDto create(BillingRequestDto request);
    BillingResponseDto getById(UUID billingId);
    List<BillingResponseDto> getByPatientId(UUID patientId);
    BillingResponseDto update(UUID billingId, BillingUpdateRequestDto request);
    BillingResponseDto markAsPaid(UUID billingId);
}
