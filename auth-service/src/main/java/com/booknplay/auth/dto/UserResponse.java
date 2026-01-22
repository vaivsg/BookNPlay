package com.booknplay.auth.dto;

import com.booknplay.auth.domain.Role;

public record UserResponse(Long id, String email, String name, Role role) {
}

