package com.hm.notification_service.event;

import java.time.Instant;
import java.util.UUID;

public record PatientDischargedEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        UUID patientId,
        String name,
        UUID branchId,
        Instant dischargedAt,
        UUID doctorId,
        UUID nurseId
) {
}
