package com.example.intranet_school.domain.service;

import com.example.intranet_school.domain.model.Horario;
import com.example.intranet_school.domain.ports.in.HorarioUseCase;
import com.example.intranet_school.domain.ports.out.HorarioRepositoryPort;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class HorarioServiceImpl implements HorarioUseCase {

    private final HorarioRepositoryPort horarioRepositoryPort;

    @Override
    public List<Horario> getAllHorarios() {
        return horarioRepositoryPort.findAll();
    }

    @Override
    public List<Horario> getHorariosByCurso(Long cursoId) {
        return horarioRepositoryPort.findByCursoId(cursoId);
    }

    @Override
    public List<Horario> getHorariosByDia(Integer dia) {
        return horarioRepositoryPort.findByDia(dia);
    }

    @Override
    public Horario createHorario(Horario horario) {
        return horarioRepositoryPort.save(horario);
    }

    @Override
    public Horario updateHorario(Long id, Horario horario) {
        horario.setId(id);
        return horarioRepositoryPort.save(horario);
    }

    @Override
    public void deleteHorario(Long id) {
        horarioRepositoryPort.deleteById(id);
    }
}
