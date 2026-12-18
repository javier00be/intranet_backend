package com.example.intranet_school.domain.ports.in;

import com.example.intranet_school.domain.model.Tarea;

import java.util.List;
import java.util.Optional;

public interface TareaUseCase {
    List<Tarea> getByCursoId(Long cursoId);
    Optional<Tarea> findById(Long id);
    Tarea save(Tarea tarea);
    void deleteById(Long id);
}
