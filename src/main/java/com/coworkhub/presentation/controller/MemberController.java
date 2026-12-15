package com.coworkhub.presentation.controller;

import com.coworkhub.business.service.MemberService;
import com.coworkhub.config.ClockConfig;
import com.coworkhub.config.CustomUserDetails;
import com.coworkhub.persistence.enums.MemberStatus;
import com.coworkhub.presentation.dto.MemberDtos.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Clock;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/miembros")
@Tag(name = "Miembros", description = "Gestión de miembros y consulta de consumo mensual")
public class MemberController {

    private final MemberService memberService;
    private final Clock clock;

    public MemberController(MemberService memberService,
                            @Qualifier(ClockConfig.SYSTEM_CLOCK) Clock clock) {
        this.memberService = memberService;
        this.clock = clock;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @Operation(summary = "Listar miembros con filtros opcionales")
    public List<MemberResponse> listMembers(@RequestParam(required = false) String nombre,
                                            @RequestParam(required = false) MemberStatus estado) {
        return memberService.listMembers(nombre, estado);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un miembro")
    public MemberResponse getMember(@PathVariable Long id,
                                    @AuthenticationPrincipal CustomUserDetails user) {
        return memberService.getMember(id, user);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @Operation(summary = "Registrar miembro y cuenta de usuario")
    public MemberResponse createMember(@Valid @RequestBody CreateMemberRequest req) {
        return memberService.createMember(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @Operation(summary = "Actualizar datos y plan del miembro")
    public MemberResponse updateMember(@PathVariable Long id, @Valid @RequestBody UpdateMemberRequest req) {
        return memberService.updateMember(id, req);
    }

    @PatchMapping("/{id}/suspender")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @Operation(summary = "Suspender miembro")
    public MemberResponse suspendMember(@PathVariable Long id) {
        return memberService.changeStatus(id, MemberStatus.SUSPENDED);
    }

    @PatchMapping("/{id}/activar")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @Operation(summary = "Reactivar miembro")
    public MemberResponse activateMember(@PathVariable Long id) {
        return memberService.changeStatus(id, MemberStatus.ACTIVE);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @Operation(summary = "Eliminar miembro sin reservas")
    public void deleteMember(@PathVariable Long id) {
        memberService.deleteMember(id);
    }

    @GetMapping("/{id}/consumo")
    @Operation(summary = "Consultar consumo mensual del miembro (mes=YYYY-MM)")
    public MonthlyConsumptionResponse getConsumption(@PathVariable Long id,
                                                     @RequestParam(required = false) String mes,
                                                     @AuthenticationPrincipal CustomUserDetails user) {
        YearMonth ym = (mes != null && !mes.isBlank()) ? YearMonth.parse(mes) : YearMonth.now(clock);
        return memberService.getConsumption(id, ym, user);
    }
}
