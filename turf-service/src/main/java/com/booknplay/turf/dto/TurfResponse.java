package com.booknplay.turf.dto;

import com.booknplay.turf.domain.OnboardingStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

public record TurfResponse(
        Long id,
        Long ownerId,
        String name,
        String address,
        double latitude,
        double longitude,
        boolean indoor,
        Set<String> sportTypes,
        OnboardingStatus status,
        BigDecimal basePrice,
        Instant createdAt,
        Instant updatedAt
) {
}

