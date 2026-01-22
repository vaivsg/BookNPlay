package com.booknplay.turf.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Set;

public record TurfRequest(
        @NotNull Long ownerId,
        @NotBlank @Size(max = 255) String name,
        @Size(max = 500) String address,
        @DecimalMin("-90.0") @DecimalMax("90.0") double latitude,
        @DecimalMin("-180.0") @DecimalMax("180.0") double longitude,
        boolean indoor,
        Set<@NotBlank String> sportTypes,
        @NotNull BigDecimal basePrice
) {
}

