package com.hm.billingservice.service.impl;

import com.hm.billingservice.dto.BillingRequestDto;
import com.hm.billingservice.dto.BillingResponseDto;
import com.hm.billingservice.dto.BillingUpdateRequestDto;
import com.hm.billingservice.entity.Billing;
import com.hm.billingservice.entity.BillingStatus;
import com.hm.billingservice.exception.BillingNotFoundException;
import com.hm.billingservice.mapper.BillingMapper;
import com.hm.billingservice.repository.BillingRepository;
import com.hm.billingservice.service.BillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BillingServiceImpl implements BillingService {

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);

    private final BillingRepository billingRepository;
    private final BillingMapper billingMapper;

    @Override
    public BillingResponseDto create(UUID patientId) {
        return createInternal(patientId, ZERO, ZERO, ZERO, ZERO);
    }

    @Override
    public BillingResponseDto create(BillingRequestDto request) {
        return createInternal(
                request.getPatientId(),
                valueOrZero(request.getConsultationFee()),
                valueOrZero(request.getRoomCharges()),
                valueOrZero(request.getMedicineCharges()),
                valueOrZero(request.getOtherCharges())
        );
    }

    @Override
    public BillingResponseDto getById(UUID billingId) {
        return billingMapper.toDto(findBilling(billingId));
    }

    @Override
    public List<BillingResponseDto> getByPatientId(UUID patientId) {
        return billingRepository.findByPatientId(patientId).stream()
                .map(billingMapper::toDto)
                .toList();
    }

    @Override
    public BillingResponseDto update(UUID billingId, BillingUpdateRequestDto request) {
        Billing billing = findBilling(billingId);
        billing.setConsultationFee(normalize(request.getConsultationFee()));
        billing.setRoomCharges(normalize(request.getRoomCharges()));
        billing.setMedicineCharges(normalize(request.getMedicineCharges()));
        billing.setOtherCharges(normalize(request.getOtherCharges()));
        billing.setTotalFees(calculateTotal(billing));
        return billingMapper.toDto(billingRepository.save(billing));
    }

    @Override
    public BillingResponseDto markAsPaid(UUID billingId) {
        Billing billing = findBilling(billingId);
        billing.setStatus(BillingStatus.PAID);
        return billingMapper.toDto(billingRepository.save(billing));
    }

    private BillingResponseDto createInternal(UUID patientId, BigDecimal consultationFee,
                                               BigDecimal roomCharges, BigDecimal medicineCharges,
                                               BigDecimal otherCharges) {
        Billing billing = new Billing();
        billing.setPatientId(patientId);
        billing.setConsultationFee(normalize(consultationFee));
        billing.setRoomCharges(normalize(roomCharges));
        billing.setMedicineCharges(normalize(medicineCharges));
        billing.setOtherCharges(normalize(otherCharges));
        billing.setTotalFees(calculateTotal(billing));
        billing.setStatus(BillingStatus.PENDING);
        return billingMapper.toDto(billingRepository.save(billing));
    }

    private Billing findBilling(UUID billingId) {
        return billingRepository.findById(billingId).orElseThrow(() ->
                new BillingNotFoundException("A billing record with id " + billingId + " does not exist."));
    }

    private BigDecimal calculateTotal(Billing billing) {
        return normalize(billing.getConsultationFee())
                .add(normalize(billing.getRoomCharges()))
                .add(normalize(billing.getMedicineCharges()))
                .add(normalize(billing.getOtherCharges()))
                .setScale(2);
    }

    private BigDecimal valueOrZero(BigDecimal value) {
        return value == null ? ZERO : value;
    }

    private BigDecimal normalize(BigDecimal value) {
        return valueOrZero(value).setScale(2);
    }
}
