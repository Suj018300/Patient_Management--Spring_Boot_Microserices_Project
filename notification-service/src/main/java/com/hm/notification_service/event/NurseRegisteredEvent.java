package com.hm.notification_service.event;

import java.time.Instant;
import java.util.UUID;

public record NurseRegisteredEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        UUID nurseId,
        String name,
        UUID branchId,
        String branchName
) {
}
