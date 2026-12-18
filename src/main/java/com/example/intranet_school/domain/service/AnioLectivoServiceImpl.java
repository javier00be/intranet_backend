package com.example.intranet_school.domain.service;

import com.example.intranet_school.domain.model.AnioLectivo;
import com.example.intranet_school.domain.ports.in.AnioLectivoUseCase;
import com.example.intranet_school.domain.ports.out.AnioLectivoRepositoryPort;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class AnioLectivoServiceImpl implements AnioLectivoUseCase {

    private final AnioLectivoRepositoryPort anioLectivoRepositoryPort;

    @Override
    public List<AnioLectivo> getAll() {
        return anioLectivoRepositoryPort.findAll();
    }

    @Override
    public Optional<AnioLectivo> getActivo() {
        return anioLectivoRepositoryPort.findActivo();
    }

    @Override
    public AnioLectivo create(AnioLectivo anioLectivo) {
        anioLectivo.setEstado(AnioLectivo.Estado.PLANIFICACION);
        return anioLectivoRepositoryPort.save(anioLectivo);
    }

    @Override
    public AnioLectivo activar(Long id) {
        AnioLectivo target = anioLectivoRepositoryPort.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Año lectivo no encontrado"));

        if (target.getEstado() == AnioLectivo.Estado.CERRADO) {
            throw new IllegalStateException("No se puede activar un año lectivo cerrado");
        }
        if (target.getEstado() == AnioLectivo.Estado.ACTIVO) {
            return target;
        }

        // Cerrar el activo actual si existe
        anioLectivoRepositoryPort.findActivo().ifPresent(activo -> {
            activo.setEstado(AnioLectivo.Estado.CERRADO);
            anioLectivoRepositoryPort.save(activo);
        });

        target.setEstado(AnioLectivo.Estado.ACTIVO);
        return anioLectivoRepositoryPort.save(target);
    }

    @Override
    public AnioLectivo cerrar(Long id) {
        AnioLectivo target = anioLectivoRepositoryPort.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Año lectivo no encontrado"));

        if (target.getEstado() == AnioLectivo.Estado.CERRADO) {
            return target;
        }

        target.setEstado(AnioLectivo.Estado.CERRADO);
        return anioLectivoRepositoryPort.save(target);
    }

    @Override
    public void delete(Long id) {
        AnioLectivo target = anioLectivoRepositoryPort.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Año lectivo no encontrado"));

        if (target.getEstado() != AnioLectivo.Estado.PLANIFICACION) {
            throw new IllegalStateException("Solo se pueden eliminar años lectivos en estado PLANIFICACION");
        }

        anioLectivoRepositoryPort.deleteById(id);
    }
}
