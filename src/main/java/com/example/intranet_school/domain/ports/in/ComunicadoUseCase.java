package com.example.intranet_school.domain.ports.in;

import com.example.intranet_school.domain.model.Comunicado;
import java.util.List;

public interface ComunicadoUseCase {
    List<Comunicado> getAll();
    List<Comunicado> getForRole(String role);
    Comunicado create(Comunicado comunicado);
    Comunicado update(Long id, Comunicado comunicado);
    void delete(Long id);
}
