package com.hm.notification_service.event;

import java.time.Instant;
import java.util.UUID;

public record PatientRegisteredEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        UUID patientId,
        String name,
        UUID branchId,
        String branchName,
        UUID doctorId,
        UUID nurseId
) {
}
