package com.hm.notification_service.service;

import com.hm.notification_service.entity.Notification;
import com.hm.notification_service.mapper.NotificationMapper;
import com.hm.notification_service.repository.NotificationRepository;
import com.hm.notification_service.service.impl.NotificationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {
    @Mock private NotificationRepository notificationRepository;
    @Mock private NotificationMapper notificationMapper;
    @InjectMocks private NotificationServiceImpl service;

    @Test
    void newSourceEventCreatesNotification() {
        UUID sourceEventId = UUID.randomUUID();
        UUID relatedId = UUID.randomUUID();
        when(notificationRepository.existsBySourceEventId(sourceEventId)).thenReturn(false);

        service.create("PATIENT_REGISTERED", "New patient admitted", relatedId, sourceEventId);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).saveAndFlush(captor.capture());
        assertEquals("PATIENT_REGISTERED", captor.getValue().getType());
        assertEquals("New patient admitted", captor.getValue().getMessage());
        assertEquals(relatedId, captor.getValue().getRelatedEntityId());
        assertEquals(sourceEventId, captor.getValue().getSourceEventId());
    }

    @Test
    void duplicateSourceEventIsSilentlySkipped() {
        UUID sourceEventId = UUID.randomUUID();
        when(notificationRepository.existsBySourceEventId(sourceEventId)).thenReturn(true);

        service.create("DOCTOR_REGISTERED", "Duplicate", UUID.randomUUID(), sourceEventId);

        verify(notificationRepository, never()).saveAndFlush(any());
    }

    @Test
    void raceConditionDataIntegrityViolationIsSilentlySkipped() {
        UUID sourceEventId = UUID.randomUUID();
        when(notificationRepository.existsBySourceEventId(sourceEventId)).thenReturn(false);
        doThrow(new DataIntegrityViolationException("duplicate"))
                .when(notificationRepository).saveAndFlush(any(Notification.class));

        service.create("NURSE_REGISTERED", "Race", UUID.randomUUID(), sourceEventId);

        verify(notificationRepository).saveAndFlush(any(Notification.class));
    }
}
