package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.enums.Role;
import jakarta.validation.constraints.NotBlank;

public class AuthDtos {
    public record LoginRequest(
            @NotBlank(message = "El usuario es obligatorio") String username,
            @NotBlank(message = "La contraseña es obligatoria") String password
    ) {}

    public record TokenResponse(
            String token,
            String type,
            long expiresIn,
            String username,
            Role role,
            Long memberId
    ) {}

    public record ProfileResponse(
            Long id,
            String username,
            Role role,
            Long memberId
    ) {}
}
