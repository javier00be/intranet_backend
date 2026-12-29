package com.example.intranet_school.domain.service;

import com.example.intranet_school.domain.event.AvisoPadresPublicadoEvent;
import com.example.intranet_school.domain.ports.out.EventPublisherPort;

import com.example.intranet_school.domain.model.Comunicado;
import com.example.intranet_school.domain.ports.in.ComunicadoUseCase;
import com.example.intranet_school.domain.ports.out.ComunicadoRepositoryPort;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class ComunicadoServiceImpl implements ComunicadoUseCase {

    private final ComunicadoRepositoryPort comunicadoRepositoryPort;
    private final EventPublisherPort eventPublisherPort;

    @Override
    public List<Comunicado> getAll() {
        return comunicadoRepositoryPort.findAll();
    }

    @Override
    public List<Comunicado> getForRole(String role) {
        Comunicado.Audiencia audienciaEspecifica = switch (role) {
            case "PADRE" -> Comunicado.Audiencia.PADRES;
            case "PROFESOR" -> Comunicado.Audiencia.PROFESORES;
            case "ESTUDIANTE" -> Comunicado.Audiencia.ESTUDIANTES;
            default -> Comunicado.Audiencia.TODOS;
        };
        return comunicadoRepositoryPort.findByAudiencias(
                List.of(Comunicado.Audiencia.TODOS, audienciaEspecifica)
        );
    }

    @Override
    public Comunicado create(Comunicado comunicado) {
        Comunicado guardado = comunicadoRepositoryPort.save(comunicado);
        // Aviso a padres: cada familia del segmento recibe una notificación en la intranet.
        if (guardado.isActivo() && guardado.esParaPadres()) {
            eventPublisherPort.publish(new AvisoPadresPublicadoEvent(guardado));
        }
        return guardado;
    }

    @Override
    public Comunicado update(Long id, Comunicado comunicado) {
        return comunicadoRepositoryPort.findById(id)
                .map(existing -> {
                    comunicado.setId(id);
                    return comunicadoRepositoryPort.save(comunicado);
                })
                .orElseThrow(() -> new RuntimeException("Comunicado no encontrado"));
    }

    @Override
    public void delete(Long id) {
        comunicadoRepositoryPort.deleteById(id);
    }
}
