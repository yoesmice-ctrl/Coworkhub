package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.enums.MemberStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class MemberDtos {

    public record CreateMemberRequest(
            @NotBlank(message = "El documento es obligatorio") String documentNumber,
            @NotBlank(message = "El nombre completo es obligatorio") String fullName,
            @NotBlank(message = "El email es obligatorio") @Email(message = "Email inválido") String email,
            @NotNull(message = "El plan es obligatorio") Long planId,
            @NotBlank(message = "El usuario es obligatorio") String username,
            @NotBlank(message = "La contraseña es obligatoria")
            @Size(min = 4, message = "La contraseña debe tener al menos 4 caracteres") String password
    ) {}

    public record UpdateMemberRequest(
            @NotBlank(message = "El nombre completo es obligatorio") String fullName,
            @NotBlank(message = "El email es obligatorio") @Email(message = "Email inválido") String email,
            @NotNull(message = "El plan es obligatorio") Long planId
    ) {}

    public record MemberResponse(
            Long id,
            String documentNumber,
            String fullName,
            String email,
            MemberStatus status,
            Long planId,
            String planName,
            String username
    ) {}

    public record MonthlyConsumptionResponse(
            Long memberId,
            String memberName,
            String month,
            int includedHours,
            BigDecimal usedHours,
            BigDecimal remainingHours,
            BigDecimal overageHours
    ) {}
}
