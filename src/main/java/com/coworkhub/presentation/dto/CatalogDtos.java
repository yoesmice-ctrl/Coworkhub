package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.enums.RoomType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

public class CatalogDtos {

    // Sedes
    public record LocationRequest(
            @NotBlank(message = "El nombre de la sede es obligatorio") String name,
            @NotBlank(message = "La ciudad es obligatoria") String city,
            @NotBlank(message = "La dirección es obligatoria") String address,
            @NotNull(message = "La hora de apertura es obligatoria") LocalTime openingTime,
            @NotNull(message = "La hora de cierre es obligatoria") LocalTime closingTime
    ) {}

    public record LocationResponse(
            Long id,
            String name,
            String city,
            String address,
            LocalTime openingTime,
            LocalTime closingTime
    ) {}

    // Equipamientos
    public record EquipmentRequest(
            @NotBlank(message = "El nombre del equipamiento es obligatorio") String name
    ) {}

    public record EquipmentResponse(Long id, String name) {}

    // Salas
    public record RoomRequest(
            @NotNull(message = "La sede es obligatoria") Long locationId,
            @NotBlank(message = "El nombre de la sala es obligatorio") String name,
            @NotNull(message = "El tipo de sala es obligatorio") RoomType type,
            @Min(value = 1, message = "La capacidad mínima es 1") int capacity,
            @NotNull(message = "La tarifa por hora es obligatoria")
            @DecimalMin(value = "0.0", message = "La tarifa no puede ser negativa") BigDecimal hourlyRate,
            Boolean active,
            List<Long> equipmentIds
    ) {}

    public record RoomResponse(
            Long id,
            Long locationId,
            String locationName,
            String name,
            RoomType type,
            int capacity,
            BigDecimal hourlyRate,
            boolean active,
            List<EquipmentResponse> equipment
    ) {}

    // Servicios adicionales
    public record AdditionalServiceRequest(
            @NotBlank(message = "El nombre del servicio es obligatorio") String name,
            @NotNull(message = "El precio unitario es obligatorio")
            @DecimalMin(value = "0.0", message = "El precio no puede ser negativo") BigDecimal unitPrice
    ) {}

    public record AdditionalServiceResponse(Long id, String name, BigDecimal unitPrice) {}

    // Planes de membresía
    public record MembershipPlanRequest(
            @NotBlank(message = "El nombre del plan es obligatorio") String name,
            @Min(value = 0, message = "Las horas incluidas no pueden ser negativas") int includedHoursPerMonth,
            @NotNull(message = "El descuento por excedente es obligatorio")
            @DecimalMin(value = "0.0") @DecimalMax(value = "100.0") BigDecimal overageDiscount,
            @Min(value = 1, message = "Debe permitir al menos 1 reserva activa") int maxActiveBookings
    ) {}

    public record MembershipPlanResponse(
            Long id,
            String name,
            int includedHoursPerMonth,
            BigDecimal overageDiscount,
            int maxActiveBookings
    ) {}
}
