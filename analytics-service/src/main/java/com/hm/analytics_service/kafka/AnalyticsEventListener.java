package com.hm.analytics_service.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hm.analytics_service.event.*;
import com.hm.analytics_service.service.AnalyticsEventService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AnalyticsEventListener {
    private final AnalyticsEventService service;
    private final ObjectMapper objectMapper;
    public AnalyticsEventListener(AnalyticsEventService service,ObjectMapper objectMapper){this.service=service;this.objectMapper=objectMapper;}

    @KafkaListener(topics="hospital-service-events",groupId="${spring.kafka.consumer.group-id:analytics-service}")
    public void hospital(ConsumerRecord<String,String> record) throws Exception {
        JsonNode envelope=objectMapper.readTree(record.value());JsonNode type=envelope.get("eventType");if(type==null)return;
        switch(type.asText()){
            case "BRANCH_CREATED" -> service.branchCreated(objectMapper.treeToValue(envelope,BranchCreatedEvent.class));
            case "DOCTOR_REGISTERED" -> service.doctorRegistered(objectMapper.treeToValue(envelope,DoctorRegisteredEvent.class));
            case "NURSE_REGISTERED" -> service.nurseRegistered(objectMapper.treeToValue(envelope,NurseRegisteredEvent.class));
            case "BRANCH_UPDATED" -> service.branchUpdated(objectMapper.treeToValue(envelope,BranchUpdatedEvent.class));
        }
    }
    @KafkaListener(topics="patient-service-events",groupId="${spring.kafka.consumer.group-id:analytics-service}")
    public void patient(ConsumerRecord<String,String> record) throws Exception {
        JsonNode envelope=objectMapper.readTree(record.value());JsonNode type=envelope.get("eventType");if(type==null)return;
        switch(type.asText()){
            case "PATIENT_REGISTERED" -> service.patientRegistered(objectMapper.treeToValue(envelope,PatientRegisteredEvent.class));
            case "PATIENT_DISCHARGED" -> service.patientDischarged(objectMapper.treeToValue(envelope,PatientDischargedEvent.class));
        }
    }
    @KafkaListener(topics="billing-service-events",groupId="${spring.kafka.consumer.group-id:analytics-service}")
    public void billing(ConsumerRecord<String,String> record) throws Exception {
        JsonNode envelope=objectMapper.readTree(record.value());JsonNode type=envelope.get("eventType");if(type==null||!"BILLING_STATUS_UPDATED".equals(type.asText()))return;
        service.billingStatusUpdated(objectMapper.treeToValue(envelope,BillingStatusUpdatedEvent.class));
    }
}
