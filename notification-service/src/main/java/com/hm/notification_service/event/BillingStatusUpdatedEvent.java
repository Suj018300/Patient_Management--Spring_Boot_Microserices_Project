package com.hm.notification_service.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BillingStatusUpdatedEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        UUID billingId,
        UUID patientId,
        BigDecimal totalFees,
        String status,
        UUID branchId,
        String branchName
) {
}
