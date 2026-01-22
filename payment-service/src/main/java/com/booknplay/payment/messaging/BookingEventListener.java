package com.booknplay.payment.messaging;

import com.booknplay.payment.domain.PaymentMethod;
import com.booknplay.payment.dto.PaymentRequest;
import com.booknplay.payment.service.PaymentProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class BookingEventListener {

    private static final Logger log = LoggerFactory.getLogger(BookingEventListener.class);

    private final PaymentProcessingService paymentProcessingService;
    private final boolean autoTriggerPayments;

    public BookingEventListener(PaymentProcessingService paymentProcessingService,
                                @Value("${booknplay.payment.auto-trigger:false}") boolean autoTriggerPayments) {
        this.paymentProcessingService = paymentProcessingService;
        this.autoTriggerPayments = autoTriggerPayments;

    }

    @KafkaListener(topics = "${booknplay.kafka.topics.booking-events:booking-events}", groupId = "payment-service")
    public void handleBookingEvent(BookingEventPayload event) {
        log.info("Received booking event {}", event);
        if (!autoTriggerPayments || event.totalPrice() == null) {
            return;
        }
        PaymentMethod method = event.methodHint() == null ? PaymentMethod.CARD : PaymentMethod.valueOf(event.methodHint().name());
        PaymentRequest request = new PaymentRequest(
                event.bookingId(),
                event.userId(),
                event.totalPrice() == null ? BigDecimal.ZERO : event.totalPrice(),
                "INR",
                method,
                true,
                event.startTime()
        );
        paymentProcessingService.processPayment(request);
    }

    public record BookingEventPayload(Long bookingId,
                                      Long turfId,
                                      Long userId,
                                      LocalDateTime startTime,
                                      LocalDateTime endTime,
                                      BigDecimal totalPrice,
                                      PaymentMethodHint methodHint) {
    }

    public enum PaymentMethodHint {
        CARD,
        UPI,
        WALLET
    }
}

