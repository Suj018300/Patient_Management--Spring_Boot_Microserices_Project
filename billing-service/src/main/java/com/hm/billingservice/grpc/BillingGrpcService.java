package com.hm.billingservice.grpc;

import billing.BillingRequest;
import billing.BillingResponse;
import billing.BillingServiceGrpc.BillingServiceImplBase;
import com.hm.billingservice.dto.BillingResponseDto;
import com.hm.billingservice.service.BillingService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@GrpcService
public class BillingGrpcService extends BillingServiceImplBase {

    private final BillingService billingService;

    @Override
    public void createBillingAccount(
            BillingRequest billingRequest,
            StreamObserver<BillingResponse> responseObserver
    ) {

        log.info("createBillingAccount request received for patientId={}", billingRequest.getPatientId());

        final UUID patientId;
        try {
            patientId = UUID.fromString(billingRequest.getPatientId());
        } catch (IllegalArgumentException ex) {
            log.warn("Invalid patientId received over gRPC: '{}'", billingRequest.getPatientId());
            responseObserver.onNext(BillingResponse.newBuilder()
                    .setAccountId("")
                    .setStatus("ERROR_INVALID_PATIENT_ID")
                    .build());
            responseObserver.onCompleted();
            return;
        }

        final UUID branchId;
        try {
            branchId = UUID.fromString(billingRequest.getBranchId());
        } catch (IllegalArgumentException ex) {
            log.warn("Invalid branchId received over gRPC: '{}'", billingRequest.getBranchId());
            responseObserver.onNext(BillingResponse.newBuilder()
                    .setAccountId("")
                    .setStatus("ERROR_INVALID_BRANCH_ID")
                    .build());
            responseObserver.onCompleted();
            return;
        }

        BillingResponseDto billing = billingService.create(
                patientId,
                branchId,
                billingRequest.getBranchName());
        BillingResponse response = BillingResponse.newBuilder()
                .setAccountId(billing.getBillingId().toString())
                .setStatus(billing.getStatus().name())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
