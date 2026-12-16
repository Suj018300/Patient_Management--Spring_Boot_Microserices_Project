package com.hm.patient_service.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.hm.patient_service.repository.PatientRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HospitalEventListenerTest {
    @Mock private PatientRepository patientRepository;
    @InjectMocks private HospitalEventListener listener;

    private final ObjectMapper objectMapper = objectMapper();

    private static ObjectMapper objectMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Test void validBranchUpdatedEnvelopeTriggersBulkUpdate() {
        listener = new HospitalEventListener(patientRepository, objectMapper);
        UUID branchId = UUID.randomUUID();
        String json = "{\"eventId\":\"" + UUID.randomUUID() + "\","
                + "\"eventType\":\"BRANCH_UPDATED\","
                + "\"occurredAt\":\"2025-01-01T00:00:00Z\","
                + "\"branchId\":\"" + branchId + "\","
                + "\"branchName\":\"New North\"}";

        listener.onHospitalEvent(new ConsumerRecord<>("hospital-service-events", 0, 0L, "key", json));

        verify(patientRepository).updateBranchNameByBranchId(branchId, "New North");
    }

    @Test void doctorRegisteredEnvelopeDoesNotTriggerBulkUpdate() {
        listener = new HospitalEventListener(patientRepository, objectMapper);
        String json = "{\"eventType\":\"DOCTOR_REGISTERED\",\"doctorId\":\"" + UUID.randomUUID()
                + "\",\"branchId\":\"" + UUID.randomUUID() + "\"}";

        listener.onHospitalEvent(new ConsumerRecord<>("hospital-service-events", 0, 0L, "key", json));

        verifyNoInteractions(patientRepository);
    }

    @Test void nurseRegisteredEnvelopeDoesNotTriggerBulkUpdate() {
        listener = new HospitalEventListener(patientRepository, objectMapper);
        String json = "{\"eventType\":\"NURSE_REGISTERED\",\"nurseId\":\"" + UUID.randomUUID()
                + "\",\"branchId\":\"" + UUID.randomUUID() + "\"}";

        listener.onHospitalEvent(new ConsumerRecord<>("hospital-service-events", 0, 0L, "key", json));

        verifyNoInteractions(patientRepository);
    }
}
