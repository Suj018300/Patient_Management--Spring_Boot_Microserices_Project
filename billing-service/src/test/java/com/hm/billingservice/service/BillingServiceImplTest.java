package com.hm.billingservice.service;

import com.hm.billingservice.dto.BillingRequestDto;
import com.hm.billingservice.dto.BillingResponseDto;
import com.hm.billingservice.dto.BillingUpdateRequestDto;
import com.hm.billingservice.entity.Billing;
import com.hm.billingservice.entity.BillingStatus;
import com.hm.billingservice.mapper.BillingMapper;
import com.hm.billingservice.repository.BillingRepository;
import com.hm.billingservice.service.impl.BillingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillingServiceImplTest {
    @Mock private BillingRepository billingRepository;
    @Mock private BillingMapper billingMapper;
    @Mock private KafkaTemplate<String, Object> kafkaTemplate;
    @InjectMocks private BillingServiceImpl service;

    @Test
    void restCreateAlwaysComputesTotalFromFourFeeFields() {
        UUID patientId = UUID.randomUUID();
        BillingRequestDto request = new BillingRequestDto(patientId,
                new BigDecimal("10"), new BigDecimal("20"), new BigDecimal("30"), new BigDecimal("40"));
        BillingResponseDto response = new BillingResponseDto();
        when(billingRepository.save(any(Billing.class))).thenAnswer(invocation -> {
            Billing billing = invocation.getArgument(0);
            billing.setBillingId(UUID.randomUUID());
            return billing;
        });
        when(billingMapper.toDto(any(Billing.class))).thenReturn(response);

        assertSame(response, service.create(request));

        verify(billingRepository).save(argThat(billing ->
                billing.getTotalFees().compareTo(new BigDecimal("100.00")) == 0
                        && billing.getStatus() == BillingStatus.PENDING));
    }

    @Test
    void grpcCreateUsesZeroFeesAndProvidedBranch() {
        UUID patientId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        BillingResponseDto response = new BillingResponseDto();
        when(billingRepository.save(any(Billing.class))).thenAnswer(invocation -> {
            Billing billing = invocation.getArgument(0);
            billing.setBillingId(UUID.randomUUID());
            return billing;
        });
        when(billingMapper.toDto(any(Billing.class))).thenReturn(response);

        assertSame(response, service.create(patientId, branchId, "North"));

        verify(billingRepository).save(argThat(billing ->
                billing.getBranchId().equals(branchId)
                        && "North".equals(billing.getBranchName())
                        && billing.getTotalFees().compareTo(BigDecimal.ZERO.setScale(2)) == 0));
    }

    @Test
    void updateRecomputesTotalAndPublishesStatusEvent() {
        UUID billingId = UUID.randomUUID();
        Billing billing = new Billing();
        billing.setBillingId(billingId);
        billing.setStatus(BillingStatus.PENDING);
        BillingUpdateRequestDto request = new BillingUpdateRequestDto(
                new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("3"), new BigDecimal("4"));
        when(billingRepository.findById(billingId)).thenReturn(Optional.of(billing));
        when(billingRepository.save(billing)).thenReturn(billing);
        when(billingMapper.toDto(billing)).thenReturn(new BillingResponseDto());

        service.update(billingId, request);

        assertEquals(0, billing.getTotalFees().compareTo(new BigDecimal("10.00")));
        verify(kafkaTemplate).send(eq("billing-service-events"), eq(billingId.toString()), any());
    }

    @Test
    void markAsPaidChangesOnlyStatusAndPublishesEvent() {
        UUID billingId = UUID.randomUUID();
        Billing billing = new Billing();
        billing.setBillingId(billingId);
        billing.setConsultationFee(new BigDecimal("10"));
        billing.setRoomCharges(new BigDecimal("20"));
        billing.setMedicineCharges(new BigDecimal("30"));
        billing.setOtherCharges(new BigDecimal("40"));
        billing.setTotalFees(new BigDecimal("100"));
        billing.setStatus(BillingStatus.PENDING);
        when(billingRepository.findById(billingId)).thenReturn(Optional.of(billing));
        when(billingRepository.save(billing)).thenReturn(billing);
        when(billingMapper.toDto(billing)).thenReturn(new BillingResponseDto());

        service.markAsPaid(billingId);

        assertEquals(BillingStatus.PAID, billing.getStatus());
        assertEquals(0, billing.getTotalFees().compareTo(new BigDecimal("100")));
        verify(kafkaTemplate).send(eq("billing-service-events"), eq(billingId.toString()), any());
    }
}
