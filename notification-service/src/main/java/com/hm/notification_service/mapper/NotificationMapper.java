package com.hm.notification_service.mapper;

import com.hm.notification_service.dto.NotificationResponseDto;
import com.hm.notification_service.entity.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationResponseDto toDto(Notification notification) {
        return new NotificationResponseDto(
                notification.getType(),
                notification.getMessage(),
                notification.getRelatedEntityId(),
                notification.getCreatedAt()
        );
    }
}
