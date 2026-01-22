package com.booknplay.booking.events;

import com.booknplay.booking.domain.BookingStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

public record BookingEvent(Long bookingId,
                           Long turfId,
                           Long userId,
                           LocalDateTime startTime,
                           LocalDateTime endTime,
                           BookingStatus status,
                           BigDecimal totalPrice,
                           Instant occurredAt) {
}

