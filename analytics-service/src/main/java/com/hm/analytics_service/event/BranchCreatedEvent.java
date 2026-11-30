package com.hm.analytics_service.event;

import java.time.Instant;
import java.util.UUID;

public record BranchCreatedEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        UUID branchId,
        String branchName
) {
}
