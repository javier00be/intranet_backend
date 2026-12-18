package com.example.intranet_school.domain.service;

import com.example.intranet_school.domain.model.PasswordResetToken;
import com.example.intranet_school.domain.ports.in.PasswordResetUseCase;
import com.example.intranet_school.domain.ports.out.EmailPort;
import com.example.intranet_school.domain.ports.out.PasswordEncryptorPort;
import com.example.intranet_school.domain.ports.out.PasswordResetTokenRepositoryPort;
import com.example.intranet_school.domain.ports.out.UsuarioRepositoryPort;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetUseCase {

    private final UsuarioRepositoryPort usuarioRepositoryPort;
    private final PasswordResetTokenRepositoryPort tokenRepositoryPort;
    private final PasswordEncryptorPort passwordEncryptorPort;
    private final EmailPort emailPort;
    private final String frontendUrl;
    private final int expiryMinutes;

    @Override
    public void requestReset(String email) {
        // No revelar si el email existe o no (previene enumeración de usuarios)
        if (!usuarioRepositoryPort.existsByEmail(email)) {
            return;
        }
        // Invalidar tokens anteriores del mismo email
        tokenRepositoryPort.deleteByEmail(email);

        PasswordResetToken token = PasswordResetToken.builder()
                .token(UUID.randomUUID().toString())
                .email(email)
                .expiresAt(LocalDateTime.now().plusMinutes(expiryMinutes))
                .usado(false)
                .build();

        tokenRepositoryPort.save(token);

        String resetLink = frontendUrl + "/reset-password?token=" + token.getToken();
        emailPort.sendPasswordResetEmail(email, resetLink);
    }

    @Override
    public void confirmReset(String tokenValue, String newPassword) {
        PasswordResetToken token = tokenRepositoryPort.findByToken(tokenValue)
                .orElseThrow(() -> new IllegalArgumentException("Token inválido"));

        if (token.isExpired()) {
            throw new IllegalArgumentException("El token ha expirado");
        }
        if (token.isUsado()) {
            throw new IllegalArgumentException("El token ya fue utilizado");
        }

        usuarioRepositoryPort.findByEmail(token.getEmail())
                .ifPresent(usuario -> {
                    usuario.setPassword(passwordEncryptorPort.encode(newPassword));
                    usuarioRepositoryPort.save(usuario);
                });

        token.setUsado(true);
        tokenRepositoryPort.save(token);
    }
}
