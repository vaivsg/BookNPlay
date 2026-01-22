package com.booknplay.turf.dto;

import com.booknplay.turf.domain.OnboardingStatus;
import jakarta.validation.constraints.NotNull;

public record TurfApprovalRequest(@NotNull OnboardingStatus status, String remarks) {
}

