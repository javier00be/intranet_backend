package com.example.intranet_school.domain.ports.out;

import com.example.intranet_school.domain.model.AnioLectivo;
import java.util.List;
import java.util.Optional;

public interface AnioLectivoRepositoryPort {
    List<AnioLectivo> findAll();
    Optional<AnioLectivo> findById(Long id);
    Optional<AnioLectivo> findActivo();
    AnioLectivo save(AnioLectivo anioLectivo);
    void deleteById(Long id);
}
