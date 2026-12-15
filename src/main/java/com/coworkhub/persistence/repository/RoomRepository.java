package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    @EntityGraph(attributePaths = {"location", "equipment"})
    List<Room> findAllByLocationId(Long locationId);

    @EntityGraph(attributePaths = {"location", "equipment"})
    @Override
    List<Room> findAll();

    @EntityGraph(attributePaths = {"location", "equipment"})
    @Override
    Optional<Room> findById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Room r JOIN FETCH r.location WHERE r.id = :id")
    Optional<Room> findByIdForUpdate(@Param("id") Long id);

    boolean existsByLocationId(Long locationId);
    boolean existsByEquipmentId(Long equipmentId);
    boolean existsByLocationIdAndNameIgnoreCase(Long locationId, String name);
    boolean existsByLocationIdAndNameIgnoreCaseAndIdNot(Long locationId, String name, Long id);
}
