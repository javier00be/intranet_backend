package com.example.intranet_school.domain.ports.in;

import com.example.intranet_school.domain.model.Horario;

import java.util.List;

public interface HorarioUseCase {
    List<Horario> getAllHorarios();
    List<Horario> getHorariosByCurso(Long cursoId);
    List<Horario> getHorariosByDia(Integer dia);
    Horario createHorario(Horario horario);
    Horario updateHorario(Long id, Horario horario);
    void deleteHorario(Long id);
}
