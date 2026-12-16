package com.hm.analytics_service.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hm.analytics_service.event.*;
import com.hm.analytics_service.service.AnalyticsEventService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyticsEventListenerTest {
    @Mock private AnalyticsEventService service;
    @InjectMocks private AnalyticsEventListener listener;

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void hospitalEnvelopeRoutesSupportedEventTypes() throws Exception {
        listener = new AnalyticsEventListener(service, objectMapper);
        UUID branchId = UUID.randomUUID();

        listener.hospital(record("{\"eventId\":\"" + UUID.randomUUID()
                + "\",\"eventType\":\"BRANCH_CREATED\",\"occurredAt\":\"2025-01-01T00:00:00Z\","
                + "\"branchId\":\"" + branchId + "\",\"branchName\":\"North\"}"));
        listener.hospital(record("{\"eventId\":\"" + UUID.randomUUID()
                + "\",\"eventType\":\"DOCTOR_REGISTERED\",\"occurredAt\":\"2025-01-01T00:00:00Z\","
                + "\"doctorId\":\"" + UUID.randomUUID() + "\",\"name\":\"Dr A\",\"branchId\":\""
                + branchId + "\",\"branchName\":\"North\"}"));
        listener.hospital(record("{\"eventId\":\"" + UUID.randomUUID()
                + "\",\"eventType\":\"NURSE_REGISTERED\",\"occurredAt\":\"2025-01-01T00:00:00Z\","
                + "\"nurseId\":\"" + UUID.randomUUID() + "\",\"name\":\"Nurse A\",\"branchId\":\""
                + branchId + "\",\"branchName\":\"North\"}"));
        listener.hospital(record("{\"eventType\":\"UNKNOWN\"}"));

        verify(service).branchCreated(any(BranchCreatedEvent.class));
        verify(service).doctorRegistered(any(DoctorRegisteredEvent.class));
        verify(service).nurseRegistered(any(NurseRegisteredEvent.class));
        verifyNoMoreInteractions(service);
    }

    @Test
    void patientEnvelopeRoutesRegisteredAndDischarged() throws Exception {
        listener = new AnalyticsEventListener(service, objectMapper);
        listener.patient(record("{\"eventId\":\"" + UUID.randomUUID()
                + "\",\"eventType\":\"PATIENT_REGISTERED\",\"occurredAt\":\"2025-01-01T00:00:00Z\","
                + "\"patientId\":\"" + UUID.randomUUID() + "\",\"name\":\"P\",\"branchId\":\""
                + UUID.randomUUID() + "\",\"branchName\":\"North\"}"));
        listener.patient(record("{\"eventId\":\"" + UUID.randomUUID()
                + "\",\"eventType\":\"PATIENT_DISCHARGED\",\"occurredAt\":\"2025-01-02T00:00:00Z\","
                + "\"patientId\":\"" + UUID.randomUUID() + "\",\"name\":\"P\",\"branchId\":\""
                + UUID.randomUUID() + "\",\"dischargedAt\":\"2025-01-02T00:00:00Z\"}"));
        listener.patient(record("{\"eventType\":\"UNKNOWN\"}"));

        verify(service).patientRegistered(any(PatientRegisteredEvent.class));
        verify(service).patientDischarged(any(PatientDischargedEvent.class));
        verifyNoMoreInteractions(service);
    }

    @Test
    void billingEnvelopeRoutesOnlyBillingStatusUpdated() throws Exception {
        listener = new AnalyticsEventListener(service, objectMapper);
        listener.billing(record("{\"eventId\":\"" + UUID.randomUUID()
                + "\",\"eventType\":\"BILLING_STATUS_UPDATED\",\"occurredAt\":\"2025-01-01T00:00:00Z\","
                + "\"billingId\":\"" + UUID.randomUUID() + "\",\"patientId\":\"" + UUID.randomUUID()
                + "\",\"totalFees\":\"25.00\",\"status\":\"PAID\",\"branchId\":\""
                + UUID.randomUUID() + "\",\"branchName\":\"North\"}"));
        listener.billing(record("{\"eventType\":\"UNKNOWN\"}"));

        verify(service).billingStatusUpdated(any(BillingStatusUpdatedEvent.class));
        verifyNoMoreInteractions(service);
    }

    private ConsumerRecord<String, String> record(String json) {
        return new ConsumerRecord<>("topic", 0, 0L, "key", json);
    }
}
