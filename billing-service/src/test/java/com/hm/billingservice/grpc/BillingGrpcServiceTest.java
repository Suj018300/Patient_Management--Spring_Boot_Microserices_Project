package com.hm.billingservice.grpc;

import billing.BillingRequest;
import billing.BillingResponse;
import com.hm.billingservice.dto.BillingResponseDto;
import com.hm.billingservice.entity.BillingStatus;
import com.hm.billingservice.service.BillingService;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillingGrpcServiceTest {
    @Mock private BillingService billingService;
    @Mock private StreamObserver<BillingResponse> responseObserver;

    @Test
    void validUuidCreatesBillingAccount() {
        UUID patientId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        UUID billingId = UUID.randomUUID();
        BillingResponseDto dto = new BillingResponseDto();
        dto.setBillingId(billingId);
        dto.setStatus(BillingStatus.PENDING);
        when(billingService.create(patientId, branchId, "North")).thenReturn(dto);
        BillingGrpcService service = new BillingGrpcService(billingService);
        BillingRequest request = BillingRequest.newBuilder()
                .setPatientId(patientId.toString())
                .setBranchId(branchId.toString())
                .setBranchName("North")
                .build();

        service.createBillingAccount(request, responseObserver);

        ArgumentCaptor<BillingResponse> captor = ArgumentCaptor.forClass(BillingResponse.class);
        verify(responseObserver).onNext(captor.capture());
        verify(responseObserver).onCompleted();
        assertEquals(billingId.toString(), captor.getValue().getAccountId());
        assertEquals("PENDING", captor.getValue().getStatus());
    }

    @Test
    void malformedPatientUuidReturnsErrorWithoutCreate() {
        BillingGrpcService service = new BillingGrpcService(billingService);
        BillingRequest request = BillingRequest.newBuilder()
                .setPatientId("not-a-uuid")
                .setBranchId(UUID.randomUUID().toString())
                .build();

        service.createBillingAccount(request, responseObserver);

        ArgumentCaptor<BillingResponse> captor = ArgumentCaptor.forClass(BillingResponse.class);
        verify(responseObserver).onNext(captor.capture());
        assertEquals("ERROR_INVALID_PATIENT_ID", captor.getValue().getStatus());
        verifyNoInteractions(billingService);
    }

    @Test
    void malformedBranchUuidReturnsErrorWithoutCreate() {
        BillingGrpcService service = new BillingGrpcService(billingService);
        BillingRequest request = BillingRequest.newBuilder()
                .setPatientId(UUID.randomUUID().toString())
                .setBranchId("bad-branch")
                .build();

        service.createBillingAccount(request, responseObserver);

        ArgumentCaptor<BillingResponse> captor = ArgumentCaptor.forClass(BillingResponse.class);
        verify(responseObserver).onNext(captor.capture());
        assertEquals("ERROR_INVALID_BRANCH_ID", captor.getValue().getStatus());
        verifyNoInteractions(billingService);
    }
}
