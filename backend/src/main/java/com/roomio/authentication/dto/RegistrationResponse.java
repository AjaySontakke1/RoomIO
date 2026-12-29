package com.roomio.authentication.dto;

import com.roomio.role.enums.RoleName;

public record RegistrationResponse(
        Long id,
        String fullName,
        String email,
        RoleName role,
        String message
) {
}
