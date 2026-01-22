package com.booknplay.turf.events;

import com.booknplay.turf.domain.OnboardingStatus;
import org.springframework.lang.Nullable;

import java.time.Instant;

public record OnboardingStatusChangedEvent(Long turfId,
                                           Long ownerId,
                                           OnboardingStatus status,
                                           @Nullable String remarks,
                                           Instant occurredAt) {
}

