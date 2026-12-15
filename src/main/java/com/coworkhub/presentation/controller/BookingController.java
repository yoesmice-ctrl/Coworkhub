package com.coworkhub.presentation.controller;

import com.coworkhub.business.service.BookingService;
import com.coworkhub.config.CustomUserDetails;
import com.coworkhub.persistence.enums.BookingStatus;
import com.coworkhub.presentation.dto.BookingDtos.*;
import com.coworkhub.presentation.dto.CatalogDtos.RoomResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Disponibilidad y Reservas", description = "Búsqueda de salas libres y ciclo de vida de reservas")
public class BookingController {

    private final BookingService bookingService;

    @GetMapping("/disponibilidad")
    @Operation(summary = "Consultar salas libres en una sede y horario")
    public List<RoomResponse> checkAvailability(
            @RequestParam Long sedeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaFin,
            @RequestParam(required = false) Integer capacidadMinima,
            @RequestParam(required = false) List<Long> equipamientoIds) {
        return bookingService.findAvailableRooms(sedeId, fecha, horaInicio, horaFin, capacidadMinima, equipamientoIds);
    }

    @PostMapping("/reservas")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear una reserva")
    public BookingResponse createBooking(@Valid @RequestBody CreateBookingRequest req,
                                         @AuthenticationPrincipal CustomUserDetails user) {
        return bookingService.createBooking(req, user);
    }

    @GetMapping("/reservas/{id}")
    @Operation(summary = "Consultar detalle de una reserva")
    public BookingResponse getBooking(@PathVariable Long id,
                                      @AuthenticationPrincipal CustomUserDetails user) {
        return bookingService.getBooking(id, user);
    }

    @GetMapping("/reservas")
    @Operation(summary = "Listar reservas con filtros")
    public List<BookingResponse> listBookings(
            @RequestParam(required = false) Long miembroId,
            @RequestParam(required = false) Long salaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) BookingStatus estado,
            @AuthenticationPrincipal CustomUserDetails user) {
        return bookingService.listBookings(miembroId, salaId, fecha, estado, user);
    }

    @PostMapping("/reservas/{id}/servicios")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Agregar servicio adicional a una reserva PENDING")
    public BookingResponse addService(@PathVariable Long id,
                                      @Valid @RequestBody BookingServiceItemRequest req,
                                      @AuthenticationPrincipal CustomUserDetails user) {
        return bookingService.addService(id, req, user);
    }

    @DeleteMapping("/reservas/{id}/servicios/{servicioId}")
    @Operation(summary = "Quitar servicio adicional de una reserva PENDING")
    public void removeService(@PathVariable Long id,
                              @PathVariable Long servicioId,
                              @AuthenticationPrincipal CustomUserDetails user) {
        bookingService.removeService(id, servicioId, user);
    }

    @PostMapping("/reservas/{id}/confirmar")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @Operation(summary = "Confirmar reserva (ADMIN / RECEPTIONIST)")
    public BookingResponse confirmBooking(@PathVariable Long id) {
        return bookingService.confirmBooking(id);
    }

    @PostMapping("/reservas/{id}/cancelar")
    @Operation(summary = "Cancelar reserva aplicando RN-08")
    public BookingResponse cancelBooking(@PathVariable Long id,
                                         @AuthenticationPrincipal CustomUserDetails user) {
        return bookingService.cancelBooking(id, user);
    }

    @PostMapping("/reservas/{id}/completar")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @Operation(summary = "Completar reserva confirmada (ADMIN / RECEPTIONIST)")
    public BookingResponse completeBooking(@PathVariable Long id) {
        return bookingService.completeBooking(id);
    }
}
