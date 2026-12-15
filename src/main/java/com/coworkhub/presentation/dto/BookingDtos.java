package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.enums.BookingStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class BookingDtos {

    public record BookingServiceItemRequest(
            @NotNull(message = "El servicio es obligatorio") Long serviceId,
            @Min(value = 1, message = "La cantidad mínima es 1") int quantity
    ) {}

    public record CreateBookingRequest(
            @NotNull(message = "La sala es obligatoria") Long roomId,
            Long memberId, // Opcional si quien crea es MEMBER (toma su propio memberId)
            @NotNull(message = "La hora de inicio es obligatoria") LocalDateTime startTime,
            @NotNull(message = "La hora de fin es obligatoria") LocalDateTime endTime,
            @Min(value = 1, message = "Debe haber al menos 1 asistente") int attendees,
            @Valid List<BookingServiceItemRequest> services
    ) {}

    public record BookingItemResponse(
            Long id,
            Long serviceId,
            String serviceName,
            int quantity,
            BigDecimal appliedUnitPrice,
            BigDecimal subtotal
    ) {}

    public record BookingResponse(
            Long id,
            Long roomId,
            String roomName,
            Long locationId,
            String locationName,
            Long memberId,
            String memberName,
            LocalDateTime startTime,
            LocalDateTime endTime,
            int attendees,
            BookingStatus status,
            BigDecimal roomCost,
            BigDecimal servicesCost,
            BigDecimal totalCost,
            BigDecimal cancellationFee,
            List<BookingItemResponse> items
    ) {}
}
