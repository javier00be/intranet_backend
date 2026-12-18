package com.example.intranet_school.infrastructure.adapter.web.security;

import com.example.intranet_school.domain.model.Estudiante;
import com.example.intranet_school.domain.model.Matricula;
import com.example.intranet_school.domain.model.Padre;
import com.example.intranet_school.domain.ports.out.EstudianteRepositoryPort;
import com.example.intranet_school.domain.ports.out.PadreRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service("dataSecurityService")
@RequiredArgsConstructor
public class DataSecurityService {

    private final PadreRepositoryPort padreRepositoryPort;
    private final EstudianteRepositoryPort estudianteRepositoryPort;

    public boolean canAccessEstudiante(Long estudianteId, Authentication auth) {
        if (estudianteId == null) return false;
        if (hasRole(auth, "DIRECTOR") || hasRole(auth, "PROFESOR")) return true;
        if (hasRole(auth, "PADRE")) {
            return padreRepositoryPort.findByUsuarioEmail(auth.getName())
                    .map(padre -> padre.getHijos() != null && padre.getHijos().stream()
                            .anyMatch(h -> estudianteId.equals(h.getId())))
                    .orElse(false);
        }
        if (hasRole(auth, "ESTUDIANTE")) {
            return estudianteRepositoryPort.findByUsuarioEmail(auth.getName())
                    .map(e -> estudianteId.equals(e.getId()))
                    .orElse(false);
        }
        return false;
    }

    /** Director: cualquiera. Padre: matrículas de sus hijos. Alumno: solo la suya. */
    public boolean canAccessMatricula(Matricula matricula, Authentication auth) {
        if (matricula == null) return false;
        if (hasRole(auth, "DIRECTOR")) return true;
        if (hasRole(auth, "PROFESOR")) return false;
        Long estudianteId = matricula.getEstudiante() != null ? matricula.getEstudiante().getId() : null;
        return canAccessEstudiante(estudianteId, auth);
    }

    /** Director: cualquiera. Padre: solo su propio perfil. */
    public boolean canAccessPadre(Padre padre, Authentication auth) {
        if (padre == null) return false;
        if (hasRole(auth, "DIRECTOR")) return true;
        if (hasRole(auth, "PADRE")) {
            return padre.getUsuario() != null
                    && auth.getName() != null
                    && auth.getName().equalsIgnoreCase(padre.getUsuario().getEmail());
        }
        return false;
    }

    public boolean isPadre(Authentication auth) {
        return hasRole(auth, "PADRE");
    }

    public List<Long> getMisHijosIds(String email) {
        return padreRepositoryPort.findByUsuarioEmail(email)
                .map(p -> p.getHijos().stream()
                        .map(Estudiante::getId)
                        .collect(Collectors.toList()))
                .orElse(Collections.emptyList());
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }
}
