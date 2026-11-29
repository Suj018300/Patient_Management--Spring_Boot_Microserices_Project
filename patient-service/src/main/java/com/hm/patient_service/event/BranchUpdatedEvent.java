package com.hm.patient_service.event;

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
