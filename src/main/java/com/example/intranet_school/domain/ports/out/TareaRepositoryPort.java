package com.example.intranet_school.domain.ports.out;

import com.example.intranet_school.domain.model.Tarea;

import java.util.List;
import java.util.Optional;

public interface TareaRepositoryPort {
    List<Tarea> findAll();
    List<Tarea> findByCursoId(Long cursoId);
    Optional<Tarea> findById(Long id);
    Tarea save(Tarea tarea);
    void deleteById(Long id);
}
