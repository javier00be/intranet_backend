package com.example.intranet_school.domain.service;

import com.example.intranet_school.domain.model.PasswordResetToken;
import com.example.intranet_school.domain.model.Usuario;
import com.example.intranet_school.domain.ports.out.EmailPort;
import com.example.intranet_school.domain.ports.out.PasswordEncryptorPort;
import com.example.intranet_school.domain.ports.out.PasswordResetTokenRepositoryPort;
import com.example.intranet_school.domain.ports.out.UsuarioRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceImplTest {

    @Mock UsuarioRepositoryPort usuarioRepositoryPort;
    @Mock PasswordResetTokenRepositoryPort tokenRepositoryPort;
    @Mock PasswordEncryptorPort passwordEncryptorPort;
    @Mock EmailPort emailPort;

    PasswordResetServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new PasswordResetServiceImpl(
                usuarioRepositoryPort, tokenRepositoryPort,
                passwordEncryptorPort, emailPort,
                "http://localhost:4200", 15);
    }

    // --- requestReset ---

    @Test
    void requestReset_whenEmailNotExists_doesNothing() {
        when(usuarioRepositoryPort.existsByEmail("noexiste@test.com")).thenReturn(false);

        service.requestReset("noexiste@test.com");

        verifyNoInteractions(tokenRepositoryPort, emailPort);
    }

    @Test
    void requestReset_whenEmailExists_deletesOldTokenAndSavesNew() {
        when(usuarioRepositoryPort.existsByEmail("test@test.com")).thenReturn(true);
        when(tokenRepositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.requestReset("test@test.com");

        verify(tokenRepositoryPort).deleteByEmail("test@test.com");
        ArgumentCaptor<PasswordResetToken> captor = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(tokenRepositoryPort).save(captor.capture());
        assertEquals("test@test.com", captor.getValue().getEmail());
        assertFalse(captor.getValue().isUsado());
        assertNotNull(captor.getValue().getToken());
        assertTrue(captor.getValue().getExpiresAt().isAfter(LocalDateTime.now()));
    }

    @Test
    void requestReset_whenEmailExists_sendsEmailWithResetLink() {
        when(usuarioRepositoryPort.existsByEmail("test@test.com")).thenReturn(true);
        when(tokenRepositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.requestReset("test@test.com");

        ArgumentCaptor<String> linkCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailPort).sendPasswordResetEmail(eq("test@test.com"), linkCaptor.capture());
        assertTrue(linkCaptor.getValue().startsWith("http://localhost:4200/reset-password?token="));
    }

    // --- confirmReset ---

    @Test
    void confirmReset_whenTokenNotFound_throwsException() {
        when(tokenRepositoryPort.findByToken("invalid")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.confirmReset("invalid", "newPass"));
        verifyNoInteractions(usuarioRepositoryPort);
    }

    @Test
    void confirmReset_whenTokenExpired_throwsException() {
        PasswordResetToken expired = PasswordResetToken.builder()
                .token("tok")
                .email("test@test.com")
                .expiresAt(LocalDateTime.now().minusMinutes(1))
                .usado(false)
                .build();
        when(tokenRepositoryPort.findByToken("tok")).thenReturn(Optional.of(expired));

        assertThrows(IllegalArgumentException.class, () -> service.confirmReset("tok", "newPass"));
        verifyNoInteractions(usuarioRepositoryPort);
    }

    @Test
    void confirmReset_whenTokenAlreadyUsed_throwsException() {
        PasswordResetToken used = PasswordResetToken.builder()
                .token("tok")
                .email("test@test.com")
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .usado(true)
                .build();
        when(tokenRepositoryPort.findByToken("tok")).thenReturn(Optional.of(used));

        assertThrows(IllegalArgumentException.class, () -> service.confirmReset("tok", "newPass"));
        verifyNoInteractions(usuarioRepositoryPort);
    }

    @Test
    void confirmReset_whenValidToken_updatesPasswordAndMarksTokenUsed() {
        PasswordResetToken token = PasswordResetToken.builder()
                .token("tok")
                .email("test@test.com")
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .usado(false)
                .build();
        Usuario usuario = new Usuario();
        usuario.setEmail("test@test.com");
        usuario.setPassword("oldHash");

        when(tokenRepositoryPort.findByToken("tok")).thenReturn(Optional.of(token));
        when(usuarioRepositoryPort.findByEmail("test@test.com")).thenReturn(Optional.of(usuario));
        when(passwordEncryptorPort.encode("newPass")).thenReturn("newHash");
        when(usuarioRepositoryPort.save(any())).thenReturn(usuario);
        when(tokenRepositoryPort.save(any())).thenReturn(token);

        service.confirmReset("tok", "newPass");

        assertEquals("newHash", usuario.getPassword());
        verify(usuarioRepositoryPort).save(usuario);
        assertTrue(token.isUsado());
        verify(tokenRepositoryPort).save(token);
    }
}
