package com.hm.notification_service.kafka;

import com.hm.notification_service.service.NotificationService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationEventListenerTest {
    @Mock private NotificationService notificationService;
    @InjectMocks private NotificationEventListener listener;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void doctorRegisteredUsesTemplateAndBranchName() {
        listener = new NotificationEventListener(notificationService, objectMapper);
        UUID eventId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();
        String json = "{\"eventId\":\"" + eventId + "\",\"eventType\":\"DOCTOR_REGISTERED\","
                + "\"occurredAt\":\"2025-01-01T00:00:00Z\",\"doctorId\":\"" + doctorId
                + "\",\"name\":\"Dr Lee\",\"branchId\":\"" + UUID.randomUUID()
                + "\",\"branchName\":\"North\"}";

        listener.onHospitalEvent(record(json));

        verify(notificationService).create("DOCTOR_REGISTERED",
                "New doctor Dr Lee registered at North", doctorId, eventId);
    }

    @Test
    void nurseRegisteredUsesTemplateAndBranchName() {
        listener = new NotificationEventListener(notificationService, objectMapper);
        UUID eventId = UUID.randomUUID();
        UUID nurseId = UUID.randomUUID();
        String json = "{\"eventId\":\"" + eventId + "\",\"eventType\":\"NURSE_REGISTERED\","
                + "\"occurredAt\":\"2025-01-01T00:00:00Z\",\"nurseId\":\"" + nurseId
                + "\",\"name\":\"Nurse Kim\",\"branchId\":\"" + UUID.randomUUID()
                + "\",\"branchName\":\"South\"}";

        listener.onHospitalEvent(record(json));

        verify(notificationService).create("NURSE_REGISTERED",
                "New nurse Nurse Kim registered at South", nurseId, eventId);
    }

    @Test
    void patientRegisteredUsesTemplateAndBranchName() {
        listener = new NotificationEventListener(notificationService, objectMapper);
        UUID eventId = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        String json = "{\"eventId\":\"" + eventId + "\",\"eventType\":\"PATIENT_REGISTERED\","
                + "\"occurredAt\":\"2025-01-01T00:00:00Z\",\"patientId\":\"" + patientId
                + "\",\"name\":\"Alice\",\"branchId\":\"" + UUID.randomUUID()
                + "\",\"branchName\":\"East\"}";

        listener.onPatientEvent(record(json));

        verify(notificationService).create("PATIENT_REGISTERED",
                "New patient Alice admitted at East", patientId, eventId);
    }

    @Test
    void patientDischargedUsesTemplate() {
        listener = new NotificationEventListener(notificationService, objectMapper);
        UUID eventId = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        String json = "{\"eventId\":\"" + eventId + "\",\"eventType\":\"PATIENT_DISCHARGED\","
                + "\"occurredAt\":\"2025-01-02T00:00:00Z\",\"patientId\":\"" + patientId
                + "\",\"name\":\"Alice\",\"branchId\":\"" + UUID.randomUUID()
                + "\",\"dischargedAt\":\"2025-01-02T00:00:00Z\"}";

        listener.onPatientEvent(record(json));

        verify(notificationService).create("PATIENT_DISCHARGED",
                "Patient Alice discharged", patientId, eventId);
    }

    @Test
    void billingStatusUsesTemplateWithBranchName() {
        listener = new NotificationEventListener(notificationService, objectMapper);
        UUID eventId = UUID.randomUUID();
        UUID billingId = UUID.randomUUID();
        String json = "{\"eventId\":\"" + eventId + "\",\"eventType\":\"BILLING_STATUS_UPDATED\","
                + "\"occurredAt\":\"2025-01-01T00:00:00Z\",\"billingId\":\"" + billingId
                + "\",\"patientId\":\"" + UUID.randomUUID() + "\",\"totalFees\":\"40.00\","
                + "\"status\":\"PAID\",\"branchId\":\"" + UUID.randomUUID()
                + "\",\"branchName\":\"West\"}";

        listener.onBillingEvent(record(json));

        verify(notificationService).create("BILLING_STATUS_UPDATED",
                "Billing #" + billingId + " at West updated to PAID", billingId, eventId);
    }

    @Test
    void unknownEventTypesAreIgnored() {
        listener = new NotificationEventListener(notificationService, objectMapper);

        listener.onHospitalEvent(record("{\"eventType\":\"BRANCH_UPDATED\"}"));
        listener.onPatientEvent(record("{\"eventType\":\"UNKNOWN\"}"));
        listener.onBillingEvent(record("{\"eventType\":\"UNKNOWN\"}"));

        verifyNoInteractions(notificationService);
    }

    private ConsumerRecord<String, String> record(String json) {
        return new ConsumerRecord<>("topic", 0, 0L, "key", json);
    }
}
