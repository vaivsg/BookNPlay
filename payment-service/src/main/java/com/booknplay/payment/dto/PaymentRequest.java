package com.booknplay.payment.dto;

import com.booknplay.payment.domain.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentRequest(
        @NotNull Long bookingId,
        @NotNull Long userId,
        @NotNull @DecimalMin("1.0") BigDecimal amount,
        @NotBlank String currency,
        @NotNull PaymentMethod method,
        boolean applyDynamicPricing,
        LocalDateTime bookingStartTime
) {
}

