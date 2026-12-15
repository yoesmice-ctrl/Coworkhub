package com.coworkhub.business.service;

import com.coworkhub.config.CustomUserDetails;
import com.coworkhub.persistence.enums.BookingStatus;
import com.coworkhub.presentation.dto.BookingDtos.*;
import com.coworkhub.presentation.dto.CatalogDtos.RoomResponse;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface BookingService {
    List<RoomResponse> findAvailableRooms(Long sedeId, LocalDate fecha, LocalTime horaInicio,
                                          LocalTime horaFin, Integer capacidadMinima, List<Long> equipamientoIds);
    BookingResponse createBooking(CreateBookingRequest req, CustomUserDetails currentUser);
    BookingResponse getBooking(Long id, CustomUserDetails currentUser);
    List<BookingResponse> listBookings(Long miembroId, Long salaId, LocalDate fecha,
                                       BookingStatus estado, CustomUserDetails currentUser);
    BookingResponse addService(Long bookingId, BookingServiceItemRequest req, CustomUserDetails currentUser);
    void removeService(Long bookingId, Long serviceId, CustomUserDetails currentUser);
    BookingResponse confirmBooking(Long id);
    BookingResponse cancelBooking(Long id, CustomUserDetails currentUser);
    BookingResponse completeBooking(Long id);
}
