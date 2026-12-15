package com.coworkhub.presentation.controller;

import com.coworkhub.business.service.CatalogService;
import com.coworkhub.presentation.dto.CatalogDtos.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Catálogos", description = "Gestión de sedes, salas, equipamientos, servicios adicionales y planes")
public class CatalogController {

    private final CatalogService catalogService;

    @GetMapping("/sedes")
    public List<LocationResponse> listLocations() { return catalogService.listLocations(); }

    @GetMapping("/sedes/{id}")
    public LocationResponse getLocation(@PathVariable Long id) { return catalogService.getLocation(id); }

    @PostMapping("/sedes")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public LocationResponse createLocation(@Valid @RequestBody LocationRequest req) { return catalogService.createLocation(req); }

    @PutMapping("/sedes/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public LocationResponse updateLocation(@PathVariable Long id, @Valid @RequestBody LocationRequest req) { return catalogService.updateLocation(id, req); }

    @DeleteMapping("/sedes/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteLocation(@PathVariable Long id) { catalogService.deleteLocation(id); }

    @GetMapping("/salas")
    public List<RoomResponse> listRooms(@RequestParam(required = false) Long sedeId) { return catalogService.listRooms(sedeId); }

    @GetMapping("/salas/{id}")
    public RoomResponse getRoom(@PathVariable Long id) { return catalogService.getRoom(id); }

    @PostMapping("/salas")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public RoomResponse createRoom(@Valid @RequestBody RoomRequest req) { return catalogService.createRoom(req); }

    @PutMapping("/salas/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RoomResponse updateRoom(@PathVariable Long id, @Valid @RequestBody RoomRequest req) { return catalogService.updateRoom(id, req); }

    @DeleteMapping("/salas/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteRoom(@PathVariable Long id) { catalogService.deleteRoom(id); }

    @GetMapping("/equipamientos")
    public List<EquipmentResponse> listEquipment() { return catalogService.listEquipment(); }

    @GetMapping("/equipamientos/{id}")
    public EquipmentResponse getEquipment(@PathVariable Long id) { return catalogService.getEquipment(id); }

    @PostMapping("/equipamientos")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public EquipmentResponse createEquipment(@Valid @RequestBody EquipmentRequest req) { return catalogService.createEquipment(req); }

    @PutMapping("/equipamientos/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public EquipmentResponse updateEquipment(@PathVariable Long id, @Valid @RequestBody EquipmentRequest req) { return catalogService.updateEquipment(id, req); }

    @DeleteMapping("/equipamientos/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteEquipment(@PathVariable Long id) { catalogService.deleteEquipment(id); }

    @GetMapping("/servicios-adicionales")
    public List<AdditionalServiceResponse> listServices() { return catalogService.listServices(); }

    @GetMapping("/servicios-adicionales/{id}")
    public AdditionalServiceResponse getService(@PathVariable Long id) { return catalogService.getService(id); }

    @PostMapping("/servicios-adicionales")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public AdditionalServiceResponse createService(@Valid @RequestBody AdditionalServiceRequest req) { return catalogService.createService(req); }

    @PutMapping("/servicios-adicionales/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public AdditionalServiceResponse updateService(@PathVariable Long id, @Valid @RequestBody AdditionalServiceRequest req) { return catalogService.updateService(id, req); }

    @DeleteMapping("/servicios-adicionales/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteService(@PathVariable Long id) { catalogService.deleteService(id); }

    @GetMapping("/planes")
    public List<MembershipPlanResponse> listPlans() { return catalogService.listPlans(); }

    @GetMapping("/planes/{id}")
    public MembershipPlanResponse getPlan(@PathVariable Long id) { return catalogService.getPlan(id); }

    @PostMapping("/planes")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public MembershipPlanResponse createPlan(@Valid @RequestBody MembershipPlanRequest req) { return catalogService.createPlan(req); }

    @PutMapping("/planes/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public MembershipPlanResponse updatePlan(@PathVariable Long id, @Valid @RequestBody MembershipPlanRequest req) { return catalogService.updatePlan(id, req); }

    @DeleteMapping("/planes/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deletePlan(@PathVariable Long id) { catalogService.deletePlan(id); }
}
