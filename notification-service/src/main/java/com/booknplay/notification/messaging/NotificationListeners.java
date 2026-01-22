package com.booknplay.notification.messaging;

import com.booknplay.notification.service.NotificationDispatcher;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

@Component
public class NotificationListeners {

    private final NotificationDispatcher notificationDispatcher;

    public NotificationListeners(NotificationDispatcher notificationDispatcher) {
        this.notificationDispatcher = notificationDispatcher;
    }

    @KafkaListener(topics = "${booknplay.kafka.topics.booking-events:booking-events}", groupId = "notification-service")
    public void onBookingEvent(BookingEventPayload event) {
        String body = "Booking " + event.bookingId() + " for turf " + event.turfId() + " is " + event.status();
        notificationDispatcher.dispatchLog("booking-events", body);
    }

    @KafkaListener(topics = "${booknplay.kafka.topics.payment-events:payment-events}", groupId = "notification-service")
    public void onPaymentEvent(PaymentEventPayload event) {
        String body = "Payment " + event.paymentId() + " for booking " + event.bookingId() + " status " + event.status();
        notificationDispatcher.dispatchLog("payment-events", body);
    }

    @KafkaListener(topics = "${booknplay.kafka.topics.onboarding-status:onboarding-status}", groupId = "notification-service")
    public void onOnboardingEvent(OnboardingEventPayload event) {
        String body = "Turf " + event.turfId() + " is now " + event.status();
        notificationDispatcher.dispatchLog("onboarding-status", body);
    }

    public record BookingEventPayload(Long bookingId,
                                      Long turfId,
                                      Long userId,
                                      LocalDateTime startTime,
                                      LocalDateTime endTime,
                                      BigDecimal totalPrice,
                                      String status,
                                      Instant occurredAt) {
    }

    public record PaymentEventPayload(Long paymentId,
                                      Long bookingId,
                                      Long userId,
                                      BigDecimal amount,
                                      String currency,
                                      String method,
                                      String status,
                                      Instant occurredAt) {
    }

    public record OnboardingEventPayload(Long turfId,
                                         Long ownerId,
                                         String status,
                                         String remarks,
                                         Instant occurredAt) {
    }
}

