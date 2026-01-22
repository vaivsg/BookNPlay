package com.booknplay.booking.client;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

public record TurfSummary(Long id,
                          Long ownerId,
                          String name,
                          String address,
                          double latitude,
                          double longitude,
                          boolean indoor,
                          Set<String> sportTypes,
                          BigDecimal basePrice,
                          Instant createdAt,
                          Instant updatedAt) {
}

