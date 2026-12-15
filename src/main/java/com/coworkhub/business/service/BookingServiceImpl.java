package com.coworkhub.business.service;

import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.exception.ForbiddenOperationException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.config.ClockConfig;
import com.coworkhub.config.CustomUserDetails;
import com.coworkhub.persistence.entity.*;
import com.coworkhub.persistence.enums.BookingStatus;
import com.coworkhub.persistence.enums.MemberStatus;
import com.coworkhub.persistence.enums.Role;
import com.coworkhub.persistence.repository.*;
import com.coworkhub.presentation.dto.BookingDtos.*;
import com.coworkhub.presentation.dto.CatalogDtos.RoomResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepo;
    private final RoomRepository roomRepo;
    private final MemberRepository memberRepo;
    private final AdditionalServiceRepository serviceRepo;
    private final CatalogServiceImpl catalogMapper;
    private final Clock clock;

    public BookingServiceImpl(BookingRepository bookingRepo,
                              RoomRepository roomRepo,
                              MemberRepository memberRepo,
                              AdditionalServiceRepository serviceRepo,
                              CatalogServiceImpl catalogMapper,
                              @Qualifier(ClockConfig.SYSTEM_CLOCK) Clock clock) {
        this.bookingRepo = bookingRepo;
        this.roomRepo = roomRepo;
        this.memberRepo = memberRepo;
        this.serviceRepo = serviceRepo;
        this.catalogMapper = catalogMapper;
        this.clock = clock;
    }

    @Override
    public List<RoomResponse> findAvailableRooms(Long sedeId, LocalDate fecha, LocalTime horaInicio,
                                                 LocalTime horaFin, Integer capacidadMinima, List<Long> equipamientoIds) {
        LocalDateTime start = LocalDateTime.of(fecha, horaInicio);
        LocalDateTime end = LocalDateTime.of(fecha, horaFin);
        validateDuration(start, end);

        Set<Long> busyIds = new HashSet<>(bookingRepo.findBusyRoomIds(sedeId, start, end));
        return roomRepo.findAllByLocationId(sedeId).stream()
                .filter(Room::isActive)
                .filter(r -> !busyIds.contains(r.getId()))
                .filter(r -> !horaInicio.isBefore(r.getLocation().getOpeningTime())
                        && !horaFin.isAfter(r.getLocation().getClosingTime()))
                .filter(r -> capacidadMinima == null || r.getCapacity() >= capacidadMinima)
                .filter(r -> equipamientoIds == null || equipamientoIds.isEmpty() ||
                        r.getEquipment().stream().map(Equipment::getId).collect(java.util.stream.Collectors.toSet())
                                .containsAll(equipamientoIds))
                .map(catalogMapper::toRoomDto)
                .toList();
    }

    @Override
    @Transactional
    public BookingResponse createBooking(CreateBookingRequest req, CustomUserDetails currentUser) {
        Long targetMemberId;
        if (currentUser.getRole() == Role.MEMBER) {
            if (req.memberId() != null && !req.memberId().equals(currentUser.getMemberId())) {
                throw new ForbiddenOperationException("Un miembro solo puede reservar a su propio nombre");
            }
            targetMemberId = currentUser.getMemberId();
        } else {
            if (req.memberId() == null) {
                throw new IllegalArgumentException("Debe indicar el memberId para crear la reserva");
            }
            targetMemberId = req.memberId();
        }

        Room room = roomRepo.findByIdForUpdate(req.roomId())
                .orElseThrow(() -> new ResourceNotFoundException("Sala no encontrada"));

        Member member = memberRepo.findById(targetMemberId)
                .orElseThrow(() -> new ResourceNotFoundException("Miembro no encontrado"));

        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new BusinessRuleException("RN-05", "El miembro está suspendido y no puede realizar reservas");
        }
        if (!room.isActive()) {
            throw new BusinessRuleException("RN-04", "La sala está inactiva");
        }
        if (req.attendees() > room.getCapacity()) {
            throw new BusinessRuleException("RN-04", "Los asistentes superan la capacidad de la sala");
        }

        validateDuration(req.startTime(), req.endTime());

        LocalDateTime now = LocalDateTime.now(clock);
        if (req.startTime().isBefore(now.plusHours(1))) {
            throw new BusinessRuleException("RN-03", "La reserva debe hacerse con al menos 1 hora de anticipación");
        }
        Location loc = room.getLocation();
        if (req.startTime().toLocalTime().isBefore(loc.getOpeningTime())
                || req.endTime().toLocalTime().isAfter(loc.getClosingTime())) {
            throw new BusinessRuleException("RN-03", "La reserva está fuera del horario de la sede");
        }

        long activeFuture = bookingRepo.countActiveFutureBookings(member.getId(), now);
        if (activeFuture >= member.getPlan().getMaxActiveBookings()) {
            throw new BusinessRuleException("RN-06", "Has alcanzado el máximo de reservas activas permitidas por tu plan");
        }

        if (bookingRepo.existsOverlappingBooking(room.getId(), req.startTime(), req.endTime())) {
            throw new BusinessRuleException("RN-01", "La sala ya está reservada en ese horario");
        }

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setMember(member);
        booking.setStartTime(req.startTime());
        booking.setEndTime(req.endTime());
        booking.setAttendees(req.attendees());
        booking.setStatus(BookingStatus.PENDING);

        if (req.services() != null) {
            for (BookingServiceItemRequest itemReq : req.services()) {
                addOrMergeService(booking, itemReq.serviceId(), itemReq.quantity());
            }
        }

        recalculateCosts(booking);
        return toDto(bookingRepo.save(booking));
    }

    @Override
    public BookingResponse getBooking(Long id, CustomUserDetails currentUser) {
        Booking b = findBooking(id);
        checkBookingOwnership(b, currentUser);
        return toDto(b);
    }

    @Override
    public List<BookingResponse> listBookings(Long miembroId, Long salaId, LocalDate fecha,
                                              BookingStatus estado, CustomUserDetails currentUser) {
        Long filterMemberId = miembroId;
        if (currentUser.getRole() == Role.MEMBER) {
            if (miembroId != null && !miembroId.equals(currentUser.getMemberId())) {
                throw new ForbiddenOperationException("Solo puedes consultar tus propias reservas");
            }
            filterMemberId = currentUser.getMemberId();
        }
        LocalDateTime desde = (fecha != null) ? fecha.atStartOfDay() : null;
        LocalDateTime hasta = (fecha != null) ? fecha.plusDays(1).atStartOfDay() : null;
        return bookingRepo.search(filterMemberId, salaId, estado, desde, hasta)
                .stream().map(this::toDto).toList();
    }

    @Override
    @Transactional
    public BookingResponse addService(Long bookingId, BookingServiceItemRequest req, CustomUserDetails currentUser) {
        Booking booking = findBooking(bookingId);
        checkBookingOwnership(booking, currentUser);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BusinessRuleException("RN-10", "Solo se pueden modificar servicios mientras la reserva está PENDING");
        }
        addOrMergeService(booking, req.serviceId(), req.quantity());
        recalculateCosts(booking);
        return toDto(bookingRepo.save(booking));
    }

    @Override
    @Transactional
    public void removeService(Long bookingId, Long serviceId, CustomUserDetails currentUser) {
        Booking booking = findBooking(bookingId);
        checkBookingOwnership(booking, currentUser);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BusinessRuleException("RN-10", "Solo se pueden modificar servicios mientras la reserva está PENDING");
        }
        BookingItem item = booking.getItems().stream()
                .filter(i -> i.getService().getId().equals(serviceId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("El servicio no está asociado a esta reserva"));
        booking.removeItem(item);
        recalculateCosts(booking);
        bookingRepo.save(booking);
    }

    @Override
    @Transactional
    public BookingResponse confirmBooking(Long id) {
        Booking booking = findBooking(id);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BusinessRuleException("RN-09", "Solo se puede confirmar una reserva en estado PENDING");
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        return toDto(bookingRepo.save(booking));
    }

    @Override
    @Transactional
    public BookingResponse cancelBooking(Long id, CustomUserDetails currentUser) {
        Booking booking = findBooking(id);
        checkBookingOwnership(booking, currentUser);

        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessRuleException("RN-09", "Solo se puede cancelar una reserva PENDING o CONFIRMED");
        }

        LocalDateTime now = LocalDateTime.now(clock);
        long minutesUntilStart = Duration.between(now, booking.getStartTime()).toMinutes();

        if (minutesUntilStart < 120) {
            throw new BusinessRuleException("RN-08", "No se puede cancelar con menos de 2 horas de anticipación o si ya empezó");
        }

        BigDecimal roomOnlyCost = booking.getTotalCost().subtract(booking.getServicesCost()).max(BigDecimal.ZERO);
        if (minutesUntilStart >= 24 * 60) {
            booking.setCancellationFee(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        } else {
            booking.setCancellationFee(roomOnlyCost.multiply(new BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP));
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setTotalCost(booking.getCancellationFee());
        return toDto(bookingRepo.save(booking));
    }

    @Override
    @Transactional
    public BookingResponse completeBooking(Long id) {
        Booking booking = findBooking(id);
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessRuleException("RN-09", "Solo se puede completar una reserva en estado CONFIRMED");
        }
        booking.setStatus(BookingStatus.COMPLETED);
        return toDto(bookingRepo.save(booking));
    }

    private void validateDuration(LocalDateTime start, LocalDateTime end) {
        if (!end.isAfter(start) || !start.toLocalDate().equals(end.toLocalDate())) {
            throw new BusinessRuleException("RN-02", "La reserva debe empezar y terminar el mismo día");
        }
        long minutes = Duration.between(start, end).toMinutes();
        if (minutes < 30 || minutes > 480 || minutes % 30 != 0) {
            throw new BusinessRuleException("RN-02", "La reserva debe durar entre 30 min y 8 h en múltiplos de 30 min");
        }
    }

    private void addOrMergeService(Booking booking, Long serviceId, int quantity) {
        AdditionalService srv = serviceRepo.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Servicio adicional no encontrado"));
        var existing = booking.getItems().stream()
                .filter(i -> i.getService().getId().equals(serviceId))
                .findFirst();
        if (existing.isPresent()) {
            existing.get().setQuantity(existing.get().getQuantity() + quantity);
        } else {
            BookingItem item = new BookingItem();
            item.setService(srv);
            item.setQuantity(quantity);
            item.setAppliedUnitPrice(srv.getUnitPrice());
            booking.addItem(item);
        }
    }

    private void recalculateCosts(Booking booking) {
        BigDecimal servicesCost = booking.getItems().stream()
                .map(i -> i.getAppliedUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        YearMonth ym = YearMonth.from(booking.getStartTime());
        List<Booking> monthBookings = bookingRepo.findMemberBookingsInMonth(
                booking.getMember().getId(),
                ym.atDay(1).atStartOfDay(),
                ym.plusMonths(1).atDay(1).atStartOfDay()
        );

        BigDecimal alreadyUsedHours = monthBookings.stream()
                .filter(b -> booking.getId() == null || !b.getId().equals(booking.getId()))
                .map(b -> BigDecimal.valueOf(Duration.between(b.getStartTime(), b.getEndTime()).toMinutes())
                        .divide(BigDecimal.valueOf(60), 4, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal currentHours = BigDecimal.valueOf(Duration.between(booking.getStartTime(), booking.getEndTime()).toMinutes())
                .divide(BigDecimal.valueOf(60), 4, RoundingMode.HALF_UP);

        BigDecimal included = BigDecimal.valueOf(booking.getMember().getPlan().getIncludedHoursPerMonth());
        BigDecimal remainingIncluded = included.subtract(alreadyUsedHours).max(BigDecimal.ZERO);
        BigDecimal billableHours = currentHours.subtract(remainingIncluded).max(BigDecimal.ZERO);

        BigDecimal discountFactor = BigDecimal.ONE.subtract(
                booking.getMember().getPlan().getOverageDiscount()
                        .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
        );
        BigDecimal roomCost = billableHours
                .multiply(booking.getRoom().getHourlyRate())
                .multiply(discountFactor)
                .setScale(2, RoundingMode.HALF_UP);

        booking.setServicesCost(servicesCost);
        booking.setTotalCost(roomCost.add(servicesCost).setScale(2, RoundingMode.HALF_UP));
    }

    private void checkBookingOwnership(Booking b, CustomUserDetails user) {
        if (user.getRole() == Role.MEMBER && !b.getMember().getId().equals(user.getMemberId())) {
            throw new ForbiddenOperationException("No tienes permiso sobre la reserva de otro miembro");
        }
    }

    private Booking findBooking(Long id) {
        return bookingRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada"));
    }

    private BookingResponse toDto(Booking b) {
        BigDecimal roomCost = b.getStatus() == BookingStatus.CANCELLED
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : b.getTotalCost().subtract(b.getServicesCost()).max(BigDecimal.ZERO);

        List<BookingItemResponse> itemDtos = b.getItems().stream()
                .map(i -> new BookingItemResponse(
                        i.getId(),
                        i.getService().getId(),
                        i.getService().getName(),
                        i.getQuantity(),
                        i.getAppliedUnitPrice(),
                        i.getAppliedUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())).setScale(2, RoundingMode.HALF_UP)
                )).toList();

        return new BookingResponse(
                b.getId(), b.getRoom().getId(), b.getRoom().getName(),
                b.getRoom().getLocation().getId(), b.getRoom().getLocation().getName(),
                b.getMember().getId(), b.getMember().getFullName(),
                b.getStartTime(), b.getEndTime(), b.getAttendees(), b.getStatus(),
                roomCost, b.getServicesCost(), b.getTotalCost(), b.getCancellationFee(), itemDtos
        );
    }
}
