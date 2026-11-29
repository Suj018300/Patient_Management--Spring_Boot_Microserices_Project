package com.hm.hospital_service.event;

import java.time.Instant;
import java.util.UUID;

public record BranchUpdatedEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        UUID branchId,
        String branchName
) {
}
