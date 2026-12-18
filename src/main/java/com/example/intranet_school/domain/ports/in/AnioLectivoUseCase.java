package com.example.intranet_school.domain.ports.in;

import com.example.intranet_school.domain.model.AnioLectivo;
import java.util.List;
import java.util.Optional;

public interface AnioLectivoUseCase {
    List<AnioLectivo> getAll();
    Optional<AnioLectivo> getActivo();
    AnioLectivo create(AnioLectivo anioLectivo);
    AnioLectivo activar(Long id);
    AnioLectivo cerrar(Long id);
    void delete(Long id);
}
