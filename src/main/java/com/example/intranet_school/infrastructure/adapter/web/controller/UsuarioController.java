package com.example.intranet_school.infrastructure.adapter.web.controller;

import com.example.intranet_school.application.dto.AuthResponse;
import com.example.intranet_school.application.dto.CambiarPasswordRequest;
import com.example.intranet_school.application.dto.RegisterRequest;
import com.example.intranet_school.domain.ports.in.AuthUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Gestión de cuentas. Reemplaza a los antiguos endpoints públicos
 * POST /api/auth/register y PATCH /api/auth/password.
 */
@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {
    private final AuthUseCase authUseCase;

    /** Solo el director crea cuentas (profesores, padres, etc.). */
    @PostMapping
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<AuthResponse> crearUsuario(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authUseCase.crearUsuario(request));
    }

    /** Cada usuario cambia su propia contraseña, sabiendo la actual. */
    @PatchMapping("/me/password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> cambiarPassword(@Valid @RequestBody CambiarPasswordRequest request,
                                                Authentication auth) {
        authUseCase.cambiarPassword(auth.getName(), request.getPasswordActual(), request.getPasswordNueva());
        return ResponseEntity.noContent().build();
    }
}
