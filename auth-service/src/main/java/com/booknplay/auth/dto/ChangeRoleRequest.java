package com.booknplay.auth.dto;

import com.booknplay.auth.domain.Role;
import jakarta.validation.constraints.NotNull;

public record ChangeRoleRequest(@NotNull Role role) {
}

