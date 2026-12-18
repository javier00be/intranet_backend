package com.example.intranet_school.infrastructure.adapter.web.security;

import com.example.intranet_school.domain.model.Estudiante;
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

    public boolean canAccessEstudiante(Long estudianteId, Authentication auth) {
        if (hasRole(auth, "DIRECTOR") || hasRole(auth, "PROFESOR")) return true;
        if (hasRole(auth, "PADRE")) {
            return padreRepositoryPort.findByUsuarioEmail(auth.getName())
                    .map(padre -> padre.getHijos().stream()
                            .anyMatch(h -> h.getId().equals(estudianteId)))
                    .orElse(false);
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
