package com.hm.notification_service.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hm.notification_service.event.BillingStatusUpdatedEvent;
import com.hm.notification_service.event.DoctorRegisteredEvent;
import com.hm.notification_service.event.NurseRegisteredEvent;
import com.hm.notification_service.event.PatientDischargedEvent;
import com.hm.notification_service.event.PatientRegisteredEvent;
import com.hm.notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "hospital-service-events", groupId = "${spring.kafka.consumer.group-id:notification-service}")
    public void onHospitalEvent(ConsumerRecord<String, String> record) {
        try {
            JsonNode envelope = objectMapper.readTree(record.value());
            JsonNode eventTypeNode = envelope.get("eventType");
            if (eventTypeNode == null) {
                return;
            }

            String eventType = eventTypeNode.asText();
            if ("DOCTOR_REGISTERED".equals(eventType)) {
                DoctorRegisteredEvent event = objectMapper.treeToValue(envelope, DoctorRegisteredEvent.class);
                notificationService.create(
                        event.eventType(),
                        "New doctor " + event.name() + " registered at " + event.branchName(),
                        event.doctorId(),
                        event.eventId()
                );
            } else if ("NURSE_REGISTERED".equals(eventType)) {
                NurseRegisteredEvent event = objectMapper.treeToValue(envelope, NurseRegisteredEvent.class);
                notificationService.create(
                        event.eventType(),
                        "New nurse " + event.name() + " registered at " + event.branchName(),
                        event.nurseId(),
                        event.eventId()
                );
            }
        } catch (Exception ex) {
            log.error("Failed to process hospital-service event", ex);
        }
    }

    @KafkaListener(topics = "patient-service-events", groupId = "${spring.kafka.consumer.group-id:notification-service}")
    public void onPatientEvent(ConsumerRecord<String, String> record) {
        try {
            JsonNode envelope = objectMapper.readTree(record.value());
            JsonNode eventTypeNode = envelope.get("eventType");
            if (eventTypeNode == null) {
                return;
            }

            String eventType = eventTypeNode.asText();
            if ("PATIENT_REGISTERED".equals(eventType)) {
                PatientRegisteredEvent event = objectMapper.treeToValue(envelope, PatientRegisteredEvent.class);
                notificationService.create(
                        event.eventType(),
                        "New patient " + event.name() + " admitted at " + event.branchName(),
                        event.patientId(),
                        event.eventId()
                );
            } else if ("PATIENT_DISCHARGED".equals(eventType)) {
                PatientDischargedEvent event = objectMapper.treeToValue(envelope, PatientDischargedEvent.class);
                notificationService.create(
                        event.eventType(),
                        "Patient " + event.name() + " discharged",
                        event.patientId(),
                        event.eventId()
                );
            }
        } catch (Exception ex) {
            log.error("Failed to process patient-service event", ex);
        }
    }

    @KafkaListener(topics = "billing-service-events", groupId = "${spring.kafka.consumer.group-id:notification-service}")
    public void onBillingEvent(ConsumerRecord<String, String> record) {
        try {
            JsonNode envelope = objectMapper.readTree(record.value());
            JsonNode eventTypeNode = envelope.get("eventType");
            if (eventTypeNode == null || !"BILLING_STATUS_UPDATED".equals(eventTypeNode.asText())) {
                return;
            }

            BillingStatusUpdatedEvent event = objectMapper.treeToValue(envelope, BillingStatusUpdatedEvent.class);
            notificationService.create(
                    event.eventType(),
                    "Billing #" + event.billingId() + " for patient " + event.patientId() + " updated to " + event.status(),
                    event.billingId(),
                    event.eventId()
            );
        } catch (Exception ex) {
            log.error("Failed to process billing-service event", ex);
        }
    }
}
