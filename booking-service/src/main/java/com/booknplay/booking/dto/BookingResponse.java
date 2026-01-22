package com.booknplay.booking.dto;

import com.booknplay.booking.domain.BookingStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

public record BookingResponse(
        Long id,
        Long turfId,
        Long userId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        BookingStatus status,
        BigDecimal totalPrice,
        String paymentId,
        Instant createdAt,
        Instant updatedAt
) {
}

