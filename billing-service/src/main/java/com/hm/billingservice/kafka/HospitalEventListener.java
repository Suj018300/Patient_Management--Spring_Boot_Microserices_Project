package com.hm.billingservice.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hm.billingservice.event.BranchUpdatedEvent;
import com.hm.billingservice.repository.BillingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class HospitalEventListener {
    private final BillingRepository billingRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "hospital-service-events",
            groupId = "${spring.kafka.consumer.group-id:billing-service}"
    )
    public void onHospitalEvent(ConsumerRecord<String, String> record) {
        try {
            JsonNode envelope = objectMapper.readTree(record.value());
            JsonNode eventType = envelope.get("eventType");
            if (eventType == null || !"BRANCH_UPDATED".equals(eventType.asText())) {
                return;
            }

            BranchUpdatedEvent event = objectMapper.treeToValue(envelope, BranchUpdatedEvent.class);
            billingRepository.updateBranchNameByBranchId(event.branchId(), event.branchName());
        } catch (Exception ex) {
            log.warn("Ignoring unrecognized or invalid hospital-service event: {}", ex.getMessage());
        }
    }
}
