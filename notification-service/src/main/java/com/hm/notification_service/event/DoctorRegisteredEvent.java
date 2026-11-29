package com.hm.notification_service.event;

import java.time.Instant;
import java.util.UUID;

public record DoctorRegisteredEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        UUID doctorId,
        String name,
        UUID branchId,
        String branchName
) {
}
