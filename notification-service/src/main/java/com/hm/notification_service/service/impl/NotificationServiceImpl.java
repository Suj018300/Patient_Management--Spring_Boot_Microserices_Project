package com.hm.notification_service.service.impl;

import com.hm.notification_service.dto.NotificationResponseDto;
import com.hm.notification_service.entity.Notification;
import com.hm.notification_service.mapper.NotificationMapper;
import com.hm.notification_service.repository.NotificationRepository;
import com.hm.notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;

    @Override
    public void create(String type, String message, UUID relatedEntityId, UUID sourceEventId) {
        if (notificationRepository.existsBySourceEventId(sourceEventId)) {
            log.debug("Skipping duplicate notification event {}", sourceEventId);
            return;
        }

        Notification notification = new Notification();
        notification.setType(type);
        notification.setMessage(message);
        notification.setRelatedEntityId(relatedEntityId);
        notification.setSourceEventId(sourceEventId);

        try {
            notificationRepository.saveAndFlush(notification);
        } catch (DataIntegrityViolationException ex) {
            log.debug("Skipping duplicate notification event {}", sourceEventId);
        }
    }

    @Override
    public List<NotificationResponseDto> getAll() {
        return notificationRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(notificationMapper::toDto)
                .toList();
    }
}
