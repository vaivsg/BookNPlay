package com.booknplay.notification.controller;

import com.booknplay.notification.service.NotificationDispatcher;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationDispatcher notificationDispatcher;

    public NotificationController(NotificationDispatcher notificationDispatcher) {
        this.notificationDispatcher = notificationDispatcher;
    }

    @PostMapping
    public ResponseEntity<Void> sendNotification(@RequestBody NotificationRequest request) {
        notificationDispatcher.dispatchEmail(request.to(), request.subject(), request.body());
        return ResponseEntity.accepted().build();
    }

    public record NotificationRequest(@Email String to,
                                      @NotBlank String subject,
                                      @NotBlank String body,
                                      Map<String, Object> metadata) {
    }
}

