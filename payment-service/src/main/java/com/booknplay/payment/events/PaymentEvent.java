package com.booknplay.payment.events;

import com.booknplay.payment.domain.PaymentMethod;
import com.booknplay.payment.domain.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentEvent(Long paymentId,
                           Long bookingId,
                           Long userId,
                           BigDecimal amount,
                           String currency,
                           PaymentMethod method,
                           PaymentStatus status,
                           Instant occurredAt) {
}

