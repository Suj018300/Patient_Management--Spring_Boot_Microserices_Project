package com.hm.billingservice.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hm.billingservice.repository.BillingRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class HospitalEventListenerTest {
    @Mock private BillingRepository billingRepository;
    @InjectMocks private HospitalEventListener listener;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .findAndRegisterModules();

    @Test
    void validBranchUpdatedEnvelopeTriggersBulkUpdate() {
        listener = new HospitalEventListener(billingRepository, objectMapper);
        UUID branchId = UUID.randomUUID();
        String json = "{\"eventId\":\"" + UUID.randomUUID()
                + "\",\"eventType\":\"BRANCH_UPDATED\",\"occurredAt\":\"2025-01-01T00:00:00Z\","
                + "\"branchId\":\"" + branchId + "\",\"branchName\":\"North New\"}";

        listener.onHospitalEvent(new ConsumerRecord<>("hospital-service-events", 0, 0L, "key", json));

        verify(billingRepository).updateBranchNameByBranchId(branchId, "North New");
    }

    @Test
    void doctorRegisteredEnvelopeDoesNotTriggerBulkUpdate() {
        listener = new HospitalEventListener(billingRepository, objectMapper);
        String json = "{\"eventType\":\"DOCTOR_REGISTERED\",\"doctorId\":\"" + UUID.randomUUID() + "\"}";

        listener.onHospitalEvent(new ConsumerRecord<>("hospital-service-events", 0, 0L, "key", json));

        verifyNoInteractions(billingRepository);
    }

    @Test
    void nurseRegisteredEnvelopeDoesNotTriggerBulkUpdate() {
        listener = new HospitalEventListener(billingRepository, objectMapper);
        String json = "{\"eventType\":\"NURSE_REGISTERED\",\"nurseId\":\"" + UUID.randomUUID() + "\"}";

        listener.onHospitalEvent(new ConsumerRecord<>("hospital-service-events", 0, 0L, "key", json));

        verifyNoInteractions(billingRepository);
    }
}
