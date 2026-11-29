package com.hm.notification_service.service;

import com.hm.notification_service.dto.NotificationResponseDto;

import java.util.List;
import java.util.UUID;

public interface NotificationService {
    void create(String type, String message, UUID relatedEntityId, UUID sourceEventId);
    List<NotificationResponseDto> getAll();
}
