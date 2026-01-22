package com.booknplay.payment.dto;

import com.booknplay.payment.domain.PaymentMethod;
import com.booknplay.payment.domain.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(Long id,
                              Long bookingId,
                              Long userId,
                              BigDecimal amount,
                              String currency,
                              PaymentMethod method,
                              PaymentStatus status,
                              String gatewayReference,
                              Instant createdAt,
                              Instant updatedAt) {
}

