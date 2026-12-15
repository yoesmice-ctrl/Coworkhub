package com.coworkhub.presentation.controller;

import com.coworkhub.config.CustomUserDetails;
import com.coworkhub.config.JwtService;
import com.coworkhub.presentation.dto.AuthDtos.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Inicio de sesión y perfil del usuario autenticado")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y obtener token JWT")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();
        String token = jwtService.generateToken(user);
        return new TokenResponse(token, "Bearer", jwtService.getExpirationSeconds(),
                user.getUsername(), user.getRole(), user.getMemberId());
    }

    @GetMapping("/perfil")
    @Operation(summary = "Obtener perfil del token activo")
    public ProfileResponse profile(@AuthenticationPrincipal CustomUserDetails user) {
        return new ProfileResponse(user.getUserId(), user.getUsername(), user.getRole(), user.getMemberId());
    }
}
