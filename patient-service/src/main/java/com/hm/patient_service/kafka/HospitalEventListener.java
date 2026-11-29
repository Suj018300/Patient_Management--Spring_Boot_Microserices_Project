package com.hm.patient_service.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hm.patient_service.event.BranchUpdatedEvent;
import com.hm.patient_service.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class HospitalEventListener {
    private final PatientRepository patientRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "hospital-service-events",
            groupId = "${spring.kafka.consumer.group-id:patient-service}"
    )
    public void onHospitalEvent(ConsumerRecord<String, String> record) {
        try {
            JsonNode envelope = objectMapper.readTree(record.value());
            JsonNode eventType = envelope.get("eventType");
            if (eventType == null || !"BRANCH_UPDATED".equals(eventType.asText())) {
                return;
            }

            BranchUpdatedEvent event = objectMapper.treeToValue(envelope, BranchUpdatedEvent.class);
            patientRepository.updateBranchNameByBranchId(event.branchId(), event.branchName());
        } catch (Exception ex) {
            log.warn("Ignoring unrecognized or invalid hospital-service event: {}", ex.getMessage());
        }
    }
}
