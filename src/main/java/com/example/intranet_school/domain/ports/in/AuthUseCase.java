package com.example.intranet_school.domain.ports.in;

import com.example.intranet_school.application.dto.AuthResponse;
import com.example.intranet_school.application.dto.LoginRequest;
import com.example.intranet_school.application.dto.RegisterRequest;

public interface AuthUseCase {
    AuthResponse login(LoginRequest request);

    /** Crea una cuenta. Solo lo usa el director: no devuelve token ni inicia sesión. */
    AuthResponse crearUsuario(RegisterRequest request);

    /** Cambia la contraseña del usuario con sesión, verificando la contraseña actual. */
    void cambiarPassword(String email, String passwordActual, String passwordNueva);
}
