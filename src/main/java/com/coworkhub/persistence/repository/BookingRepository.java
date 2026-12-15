package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.enums.BookingStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @EntityGraph(attributePaths = {"room", "room.location", "member", "member.plan", "items", "items.service"})
    @Override
    Optional<Booking> findById(Long id);

    @EntityGraph(attributePaths = {"room", "room.location", "member", "items", "items.service"})
    @Query("""
        SELECT b FROM Booking b
        WHERE (:miembroId IS NULL OR b.member.id = :miembroId)
          AND (:salaId IS NULL OR b.room.id = :salaId)
          AND (:estado IS NULL OR b.status = :estado)
          AND (:desde IS NULL OR b.startTime >= :desde)
          AND (:hasta IS NULL OR b.startTime < :hasta)
        ORDER BY b.startTime DESC
    """)
    List<Booking> search(
            @Param("miembroId") Long miembroId,
            @Param("salaId") Long salaId,
            @Param("estado") BookingStatus estado,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );

    @Query("""
        SELECT COUNT(b) > 0 FROM Booking b
        WHERE b.room.id = :roomId
          AND b.status IN (com.coworkhub.persistence.enums.BookingStatus.PENDING,
                           com.coworkhub.persistence.enums.BookingStatus.CONFIRMED)
          AND b.startTime < :endTime
          AND b.endTime > :startTime
    """)
    boolean existsOverlappingBooking(
            @Param("roomId") Long roomId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query("""
        SELECT DISTINCT b.room.id FROM Booking b
        WHERE b.room.location.id = :locationId
          AND b.status IN (com.coworkhub.persistence.enums.BookingStatus.PENDING,
                           com.coworkhub.persistence.enums.BookingStatus.CONFIRMED)
          AND b.startTime < :endTime
          AND b.endTime > :startTime
    """)
    List<Long> findBusyRoomIds(
            @Param("locationId") Long locationId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query("""
        SELECT COUNT(b) FROM Booking b
        WHERE b.member.id = :memberId
          AND b.status IN (com.coworkhub.persistence.enums.BookingStatus.PENDING,
                           com.coworkhub.persistence.enums.BookingStatus.CONFIRMED)
          AND b.endTime > :now
    """)
    long countActiveFutureBookings(@Param("memberId") Long memberId, @Param("now") LocalDateTime now);

    @Query("""
        SELECT b FROM Booking b
        WHERE b.member.id = :memberId
          AND b.status IN (com.coworkhub.persistence.enums.BookingStatus.PENDING,
                           com.coworkhub.persistence.enums.BookingStatus.CONFIRMED,
                           com.coworkhub.persistence.enums.BookingStatus.COMPLETED)
          AND b.startTime >= :monthStart
          AND b.startTime < :monthEnd
    """)
    List<Booking> findMemberBookingsInMonth(
            @Param("memberId") Long memberId,
            @Param("monthStart") LocalDateTime monthStart,
            @Param("monthEnd") LocalDateTime monthEnd
    );

    boolean existsByMemberId(Long memberId);
    boolean existsByRoomId(Long roomId);
    boolean existsByRoomIdAndEndTimeAfterAndStatusIn(Long roomId, LocalDateTime now, List<BookingStatus> statuses);
}
