package com.hm.notification_service.dto;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponseDto(
        String type,
        String message,
        UUID relatedEntityId,
        Instant createdAt
) {
}
