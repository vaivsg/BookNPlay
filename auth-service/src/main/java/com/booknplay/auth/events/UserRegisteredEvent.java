package com.booknplay.auth.events;

import com.booknplay.auth.domain.Role;

import java.time.Instant;

public record UserRegisteredEvent(Long userId, String email, Role role, Instant registeredAt) {
}

