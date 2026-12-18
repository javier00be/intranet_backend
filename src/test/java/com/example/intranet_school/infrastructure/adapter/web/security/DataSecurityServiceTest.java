package com.example.intranet_school.infrastructure.adapter.web.security;

import com.example.intranet_school.domain.model.Estudiante;
import com.example.intranet_school.domain.model.Matricula;
import com.example.intranet_school.domain.model.Padre;
import com.example.intranet_school.domain.model.Usuario;
import com.example.intranet_school.domain.ports.out.EstudianteRepositoryPort;
import com.example.intranet_school.domain.ports.out.PadreRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataSecurityServiceTest {

    @Mock PadreRepositoryPort padreRepositoryPort;
    @Mock EstudianteRepositoryPort estudianteRepositoryPort;
    @InjectMocks DataSecurityService service;

    private Authentication mockAuth(String email, String role) {
        Authentication auth = mock(Authentication.class);
        lenient().when(auth.getName()).thenReturn(email);
        Collection<GrantedAuthority> authorities =
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role));
        doReturn(authorities).when(auth).getAuthorities();
        return auth;
    }

    @Test
    void canAccessEstudiante_directorAlwaysAllowed() {
        Authentication auth = mockAuth("director@school.com", "DIRECTOR");
        assertTrue(service.canAccessEstudiante(99L, auth));
        verifyNoInteractions(padreRepositoryPort);
    }

    @Test
    void canAccessEstudiante_profesorAlwaysAllowed() {
        Authentication auth = mockAuth("prof@school.com", "PROFESOR");
        assertTrue(service.canAccessEstudiante(99L, auth));
        verifyNoInteractions(padreRepositoryPort);
    }

    @Test
    void canAccessEstudiante_padreWithHijo_allowed() {
        Estudiante hijo = Estudiante.builder().id(5L).build();
        Padre padre = Padre.builder().hijos(List.of(hijo)).build();
        when(padreRepositoryPort.findByUsuarioEmail("padre@school.com")).thenReturn(Optional.of(padre));
        Authentication auth = mockAuth("padre@school.com", "PADRE");

        assertTrue(service.canAccessEstudiante(5L, auth));
    }

    @Test
    void canAccessEstudiante_padreOtherStudent_denied() {
        Estudiante hijo = Estudiante.builder().id(5L).build();
        Padre padre = Padre.builder().hijos(List.of(hijo)).build();
        when(padreRepositoryPort.findByUsuarioEmail("padre@school.com")).thenReturn(Optional.of(padre));
        Authentication auth = mockAuth("padre@school.com", "PADRE");

        assertFalse(service.canAccessEstudiante(99L, auth));
    }

    @Test
    void canAccessEstudiante_padreNotFound_denied() {
        when(padreRepositoryPort.findByUsuarioEmail("padre@school.com")).thenReturn(Optional.empty());
        Authentication auth = mockAuth("padre@school.com", "PADRE");

        assertFalse(service.canAccessEstudiante(5L, auth));
    }

    @Test
    void getMisHijosIds_returnsHijosIds() {
        Estudiante h1 = Estudiante.builder().id(1L).build();
        Estudiante h2 = Estudiante.builder().id(2L).build();
        Padre padre = Padre.builder().hijos(List.of(h1, h2)).build();
        when(padreRepositoryPort.findByUsuarioEmail("padre@school.com")).thenReturn(Optional.of(padre));

        List<Long> ids = service.getMisHijosIds("padre@school.com");

        assertEquals(List.of(1L, 2L), ids);
    }

    @Test
    void getMisHijosIds_padreNotFound_returnsEmpty() {
        when(padreRepositoryPort.findByUsuarioEmail("unknown@school.com")).thenReturn(Optional.empty());

        assertTrue(service.getMisHijosIds("unknown@school.com").isEmpty());
    }

    @Test
    void isPadre_returnsTrueForPadreRole() {
        Authentication auth = mockAuth("padre@school.com", "PADRE");
        assertTrue(service.isPadre(auth));
    }

    @Test
    void isPadre_returnsFalseForDirector() {
        Authentication auth = mockAuth("dir@school.com", "DIRECTOR");
        assertFalse(service.isPadre(auth));
    }

    @Test
    void canAccessEstudiante_estudianteSoloElPropio() {
        Estudiante propio = Estudiante.builder().id(7L).build();
        when(estudianteRepositoryPort.findByUsuarioEmail("alumno@school.com")).thenReturn(Optional.of(propio));
        Authentication auth = mockAuth("alumno@school.com", "ESTUDIANTE");

        assertTrue(service.canAccessEstudiante(7L, auth));
        assertFalse(service.canAccessEstudiante(8L, auth));
    }

    @Test
    void canAccessMatricula_padreSoloDeSusHijos() {
        Estudiante hijo = Estudiante.builder().id(5L).build();
        Padre padre = Padre.builder().hijos(List.of(hijo)).build();
        when(padreRepositoryPort.findByUsuarioEmail("padre@school.com")).thenReturn(Optional.of(padre));
        Authentication auth = mockAuth("padre@school.com", "PADRE");

        Matricula deSuHijo = Matricula.builder().estudiante(hijo).build();
        Matricula deOtro = Matricula.builder().estudiante(Estudiante.builder().id(99L).build()).build();

        assertTrue(service.canAccessMatricula(deSuHijo, auth));
        assertFalse(service.canAccessMatricula(deOtro, auth));
    }

    @Test
    void canAccessMatricula_profesorDenegado() {
        Authentication auth = mockAuth("prof@school.com", "PROFESOR");
        Matricula m = Matricula.builder().estudiante(Estudiante.builder().id(5L).build()).build();
        assertFalse(service.canAccessMatricula(m, auth));
    }

    @Test
    void canAccessPadre_soloSuPropioPerfil() {
        Authentication auth = mockAuth("padre@school.com", "PADRE");
        Padre propio = Padre.builder().usuario(Usuario.builder().email("padre@school.com").build()).build();
        Padre otro = Padre.builder().usuario(Usuario.builder().email("otro@school.com").build()).build();

        assertTrue(service.canAccessPadre(propio, auth));
        assertFalse(service.canAccessPadre(otro, auth));
    }

    @Test
    void canAccessPadre_directorPermitido() {
        Authentication auth = mockAuth("dir@school.com", "DIRECTOR");
        Padre otro = Padre.builder().usuario(Usuario.builder().email("otro@school.com").build()).build();
        assertTrue(service.canAccessPadre(otro, auth));
    }
}
