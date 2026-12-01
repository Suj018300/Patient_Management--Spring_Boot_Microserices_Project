package com.hm.notification_service.controller;

import com.hm.notification_service.dto.NotificationResponseDto;
import com.hm.notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @GetMapping
    public List<NotificationResponseDto> getAll() {
        return notificationService.getAll();
    }
}
