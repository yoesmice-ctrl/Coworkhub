package com.coworkhub.business.service;

import com.coworkhub.presentation.dto.CatalogDtos.*;
import java.util.List;

public interface CatalogService {
    // Sedes
    List<LocationResponse> listLocations();
    LocationResponse getLocation(Long id);
    LocationResponse createLocation(LocationRequest req);
    LocationResponse updateLocation(Long id, LocationRequest req);
    void deleteLocation(Long id);

    // Salas
    List<RoomResponse> listRooms(Long sedeId);
    RoomResponse getRoom(Long id);
    RoomResponse createRoom(RoomRequest req);
    RoomResponse updateRoom(Long id, RoomRequest req);
    void deleteRoom(Long id);

    // Equipamientos
    List<EquipmentResponse> listEquipment();
    EquipmentResponse getEquipment(Long id);
    EquipmentResponse createEquipment(EquipmentRequest req);
    EquipmentResponse updateEquipment(Long id, EquipmentRequest req);
    void deleteEquipment(Long id);

    // Servicios adicionales
    List<AdditionalServiceResponse> listServices();
    AdditionalServiceResponse getService(Long id);
    AdditionalServiceResponse createService(AdditionalServiceRequest req);
    AdditionalServiceResponse updateService(Long id, AdditionalServiceRequest req);
    void deleteService(Long id);

    // Planes
    List<MembershipPlanResponse> listPlans();
    MembershipPlanResponse getPlan(Long id);
    MembershipPlanResponse createPlan(MembershipPlanRequest req);
    MembershipPlanResponse updatePlan(Long id, MembershipPlanRequest req);
    void deletePlan(Long id);
}
