package com.booknplay.turf.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TurfSlotResponse(Long id, LocalDateTime startTime, LocalDateTime endTime, BigDecimal price, boolean available) {
}

