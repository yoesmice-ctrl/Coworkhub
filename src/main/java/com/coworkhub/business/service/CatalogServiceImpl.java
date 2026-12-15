package com.coworkhub.business.service;

import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.persistence.entity.*;
import com.coworkhub.persistence.repository.*;
import com.coworkhub.presentation.dto.CatalogDtos.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogServiceImpl implements CatalogService {

    private final LocationRepository locationRepo;
    private final RoomRepository roomRepo;
    private final EquipmentRepository equipmentRepo;
    private final AdditionalServiceRepository serviceRepo;
    private final MembershipPlanRepository planRepo;
    private final MemberRepository memberRepo;
    private final BookingRepository bookingRepo;
    private final BookingItemRepository bookingItemRepo;

    @Override
    public List<LocationResponse> listLocations() {
        return locationRepo.findAll().stream().map(this::toLocationDto).toList();
    }

    @Override
    public LocationResponse getLocation(Long id) {
        return toLocationDto(findLocation(id));
    }

    @Override
    @Transactional
    public LocationResponse createLocation(LocationRequest req) {
        validateSchedule(req);
        Location loc = new Location();
        applyLocation(loc, req);
        return toLocationDto(locationRepo.save(loc));
    }

    @Override
    @Transactional
    public LocationResponse updateLocation(Long id, LocationRequest req) {
        validateSchedule(req);
        Location loc = findLocation(id);
        applyLocation(loc, req);
        return toLocationDto(locationRepo.save(loc));
    }

    @Override
    @Transactional
    public void deleteLocation(Long id) {
        Location loc = findLocation(id);
        if (roomRepo.existsByLocationId(id)) {
            throw new BusinessRuleException("RN-12", "No se puede eliminar una sede con salas asociadas");
        }
        locationRepo.delete(loc);
    }

    private void validateSchedule(LocationRequest req) {
        if (!req.closingTime().isAfter(req.openingTime())) {
            throw new IllegalArgumentException("La hora de cierre debe ser posterior a la de apertura");
        }
    }

    private void applyLocation(Location loc, LocationRequest req) {
        loc.setName(req.name().trim());
        loc.setCity(req.city().trim());
        loc.setAddress(req.address().trim());
        loc.setOpeningTime(req.openingTime());
        loc.setClosingTime(req.closingTime());
    }

    @Override
    public List<RoomResponse> listRooms(Long sedeId) {
        List<Room> rooms = (sedeId != null) ? roomRepo.findAllByLocationId(sedeId) : roomRepo.findAll();
        return rooms.stream().map(this::toRoomDto).toList();
    }

    @Override
    public RoomResponse getRoom(Long id) {
        return toRoomDto(findRoom(id));
    }

    @Override
    @Transactional
    public RoomResponse createRoom(RoomRequest req) {
        Location loc = findLocation(req.locationId());
        if (roomRepo.existsByLocationIdAndNameIgnoreCase(loc.getId(), req.name().trim())) {
            throw new BusinessRuleException("RN-11", "Ya existe una sala con ese nombre en esta sede");
        }
        Room room = new Room();
        applyRoom(room, req, loc);
        return toRoomDto(roomRepo.save(room));
    }

    @Override
    @Transactional
    public RoomResponse updateRoom(Long id, RoomRequest req) {
        Room room = findRoom(id);
        Location loc = findLocation(req.locationId());
        if (roomRepo.existsByLocationIdAndNameIgnoreCaseAndIdNot(loc.getId(), req.name().trim(), id)) {
            throw new BusinessRuleException("RN-11", "Ya existe otra sala con ese nombre en esta sede");
        }
        applyRoom(room, req, loc);
        return toRoomDto(roomRepo.save(room));
    }

    @Override
    @Transactional
    public void deleteRoom(Long id) {
        Room room = findRoom(id);
        if (bookingRepo.existsByRoomId(id)) {
            throw new BusinessRuleException("RN-12", "No se puede eliminar una sala con reservas asociadas");
        }
        roomRepo.delete(room);
    }

    private void applyRoom(Room room, RoomRequest req, Location loc) {
        room.setLocation(loc);
        room.setName(req.name().trim());
        room.setType(req.type());
        room.setCapacity(req.capacity());
        room.setHourlyRate(req.hourlyRate());
        room.setActive(req.active() == null || req.active());
        Set<Equipment> eqs = new HashSet<>();
        if (req.equipmentIds() != null && !req.equipmentIds().isEmpty()) {
            eqs.addAll(equipmentRepo.findAllById(req.equipmentIds()));
            if (eqs.size() != new HashSet<>(req.equipmentIds()).size()) {
                throw new ResourceNotFoundException("Uno o más equipamientos no existen");
            }
        }
        room.setEquipment(eqs);
    }
    @Override
    public List<EquipmentResponse> listEquipment() {
        return equipmentRepo.findAll().stream().map(e -> new EquipmentResponse(e.getId(), e.getName())).toList();
    }

    @Override
    public EquipmentResponse getEquipment(Long id) {
        Equipment e = equipmentRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Equipamiento no encontrado"));
        return new EquipmentResponse(e.getId(), e.getName());
    }

    @Override
    @Transactional
    public EquipmentResponse createEquipment(EquipmentRequest req) {
        if (equipmentRepo.existsByNameIgnoreCase(req.name().trim())) {
            throw new BusinessRuleException("RN-11", "Ya existe un equipamiento con ese nombre");
        }
        Equipment e = new Equipment();
        e.setName(req.name().trim());
        e = equipmentRepo.save(e);
        return new EquipmentResponse(e.getId(), e.getName());
    }

    @Override
    @Transactional
    public EquipmentResponse updateEquipment(Long id, EquipmentRequest req) {
        Equipment e = equipmentRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Equipamiento no encontrado"));
        if (equipmentRepo.existsByNameIgnoreCaseAndIdNot(req.name().trim(), id)) {
            throw new BusinessRuleException("RN-11", "Ya existe otro equipamiento con ese nombre");
        }
        e.setName(req.name().trim());
        e = equipmentRepo.save(e);
        return new EquipmentResponse(e.getId(), e.getName());
    }

    @Override
    @Transactional
    public void deleteEquipment(Long id) {
        Equipment e = equipmentRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Equipamiento no encontrado"));
        if (roomRepo.existsByEquipmentId(id)) {
            throw new BusinessRuleException("RN-12", "No se puede eliminar un equipamiento asignado a una sala");
        }
        equipmentRepo.delete(e);
    }

    @Override
    public List<AdditionalServiceResponse> listServices() {
        return serviceRepo.findAll().stream().map(s -> new AdditionalServiceResponse(s.getId(), s.getName(), s.getUnitPrice())).toList();
    }

    @Override
    public AdditionalServiceResponse getService(Long id) {
        AdditionalService s = serviceRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Servicio adicional no encontrado"));
        return new AdditionalServiceResponse(s.getId(), s.getName(), s.getUnitPrice());
    }

    @Override
    @Transactional
    public AdditionalServiceResponse createService(AdditionalServiceRequest req) {
        if (serviceRepo.existsByNameIgnoreCase(req.name().trim())) {
            throw new BusinessRuleException("RN-11", "Ya existe un servicio con ese nombre");
        }
        AdditionalService s = new AdditionalService();
        s.setName(req.name().trim());
        s.setUnitPrice(req.unitPrice());
        s = serviceRepo.save(s);
        return new AdditionalServiceResponse(s.getId(), s.getName(), s.getUnitPrice());
    }

    @Override
    @Transactional
    public AdditionalServiceResponse updateService(Long id, AdditionalServiceRequest req) {
        AdditionalService s = serviceRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Servicio adicional no encontrado"));
        if (serviceRepo.existsByNameIgnoreCaseAndIdNot(req.name().trim(), id)) {
            throw new BusinessRuleException("RN-11", "Ya existe otro servicio con ese nombre");
        }
        s.setName(req.name().trim());
        s.setUnitPrice(req.unitPrice());
        s = serviceRepo.save(s);
        return new AdditionalServiceResponse(s.getId(), s.getName(), s.getUnitPrice());
    }

    @Override
    @Transactional
    public void deleteService(Long id) {
        AdditionalService s = serviceRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Servicio adicional no encontrado"));
        if (bookingItemRepo.existsByServiceId(id)) {
            throw new BusinessRuleException("RN-12", "No se puede eliminar un servicio usado en reservas");
        }
        serviceRepo.delete(s);
    }

    @Override
    public List<MembershipPlanResponse> listPlans() {
        return planRepo.findAll().stream().map(this::toPlanDto).toList();
    }

    @Override
    public MembershipPlanResponse getPlan(Long id) {
        MembershipPlan p = planRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Plan no encontrado"));
        return toPlanDto(p);
    }

    @Override
    @Transactional
    public MembershipPlanResponse createPlan(MembershipPlanRequest req) {
        if (planRepo.existsByNameIgnoreCase(req.name().trim())) {
            throw new BusinessRuleException("RN-11", "Ya existe un plan con ese nombre");
        }
        MembershipPlan p = new MembershipPlan();
        applyPlan(p, req);
        return toPlanDto(planRepo.save(p));
    }

    @Override
    @Transactional
    public MembershipPlanResponse updatePlan(Long id, MembershipPlanRequest req) {
        MembershipPlan p = planRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Plan no encontrado"));
        if (planRepo.existsByNameIgnoreCaseAndIdNot(req.name().trim(), id)) {
            throw new BusinessRuleException("RN-11", "Ya existe otro plan con ese nombre");
        }
        applyPlan(p, req);
        return toPlanDto(planRepo.save(p));
    }

    @Override
    @Transactional
    public void deletePlan(Long id) {
        MembershipPlan p = planRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Plan no encontrado"));
        if (memberRepo.existsByPlanId(id)) {
            throw new BusinessRuleException("RN-12", "No se puede eliminar un plan con miembros asignados");
        }
        planRepo.delete(p);
    }

    private void applyPlan(MembershipPlan p, MembershipPlanRequest req) {
        p.setName(req.name().trim());
        p.setIncludedHoursPerMonth(req.includedHoursPerMonth());
        p.setOverageDiscount(req.overageDiscount());
        p.setMaxActiveBookings(req.maxActiveBookings());
    }

    private Location findLocation(Long id) {
        return locationRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Sede no encontrada"));
    }

    private Room findRoom(Long id) {
        return roomRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Sala no encontrada"));
    }

    private LocationResponse toLocationDto(Location l) {
        return new LocationResponse(l.getId(), l.getName(), l.getCity(), l.getAddress(), l.getOpeningTime(), l.getClosingTime());
    }

    public RoomResponse toRoomDto(Room r) {
        List<EquipmentResponse> eqs = r.getEquipment().stream()
                .map(e -> new EquipmentResponse(e.getId(), e.getName()))
                .toList();
        return new RoomResponse(r.getId(), r.getLocation().getId(), r.getLocation().getName(),
                r.getName(), r.getType(), r.getCapacity(), r.getHourlyRate(), r.isActive(), eqs);
    }

    private MembershipPlanResponse toPlanDto(MembershipPlan p) {
        return new MembershipPlanResponse(p.getId(), p.getName(), p.getIncludedHoursPerMonth(),
                p.getOverageDiscount(), p.getMaxActiveBookings());
    }
}
