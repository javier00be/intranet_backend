package com.example.intranet_school.infrastructure.service;

import com.example.intranet_school.domain.model.Comunicado;
import com.example.intranet_school.domain.model.Estudiante;
import com.example.intranet_school.domain.model.Padre;
import com.example.intranet_school.domain.ports.out.EstudianteRepositoryPort;
import com.example.intranet_school.domain.ports.out.PadreRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Calcula qué familias reciben un aviso según su segmento (nivel, grado, sección). */
@Service
@RequiredArgsConstructor
public class DestinatariosAvisoService {

    private final EstudianteRepositoryPort estudianteRepositoryPort;
    private final PadreRepositoryPort padreRepositoryPort;

    /** Padres activos con al menos un hijo dentro del segmento, sin repetir. Clave: id de usuario. */
    @Transactional(readOnly = true)
    public Map<Long, Padre> padresDestinatarios(Comunicado comunicado) {
        Map<Long, Padre> padres = new LinkedHashMap<>();
        if (comunicado == null || !comunicado.esParaPadres()) return padres;
        for (Estudiante e : estudianteRepositoryPort.findAll()) {
            if (!comunicado.aplicaA(e)) continue;
            for (Padre p : padreRepositoryPort.findByHijoId(e.getId())) {
                if (p.isActivo() && p.getUsuario() != null) {
                    padres.putIfAbsent(p.getUsuario().getId(), p);
                }
            }
        }
        return padres;
    }

    /** Un padre ve un aviso con segmento solo si alguno de sus hijos está en ese segmento. */
    public boolean padreLoVe(Comunicado comunicado, List<Estudiante> hijos) {
        if (!comunicado.tieneSegmento()) return true;
        return hijos != null && hijos.stream().anyMatch(comunicado::aplicaA);
    }
}
