package com.hm.analytics_service.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name="processed_events")
public class ProcessedEvent {
    @Id private UUID eventId;
    public ProcessedEvent(){} public ProcessedEvent(UUID eventId){this.eventId=eventId;}
    public UUID getEventId(){return eventId;} public void setEventId(UUID eventId){this.eventId=eventId;}
}
