package com.booknplay.booking.dto;

import java.math.BigDecimal;

public record TurfSearchResult(Long turfId,
                               String name,
                               double latitude,
                               double longitude,
                               double distanceKm,
                               BigDecimal basePrice,
                               boolean indoor) {
}

