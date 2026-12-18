package com.example.intranet_school.domain.ports.out;

import com.example.intranet_school.domain.model.Comunicado;
import java.util.List;
import java.util.Optional;

public interface ComunicadoRepositoryPort {
    List<Comunicado> findAll();
    List<Comunicado> findByAudiencias(List<Comunicado.Audiencia> audiencias);
    Optional<Comunicado> findById(Long id);
    Comunicado save(Comunicado comunicado);
    void deleteById(Long id);
}
