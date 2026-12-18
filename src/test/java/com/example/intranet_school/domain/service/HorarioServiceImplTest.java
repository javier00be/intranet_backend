package com.example.intranet_school.domain.service;

import com.example.intranet_school.domain.model.Curso;
import com.example.intranet_school.domain.model.Horario;
import com.example.intranet_school.domain.ports.out.HorarioRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HorarioServiceImplTest {

    @Mock HorarioRepositoryPort horarioRepositoryPort;
    @InjectMocks HorarioServiceImpl horarioService;

    @Test
    void getAllHorarios_delegatesToPort() {
        List<Horario> horarios = List.of(new Horario(), new Horario());
        when(horarioRepositoryPort.findAll()).thenReturn(horarios);

        List<Horario> result = horarioService.getAllHorarios();

        assertEquals(2, result.size());
        verify(horarioRepositoryPort).findAll();
    }

    @Test
    void getHorariosByCurso_delegatesToPort() {
        List<Horario> horarios = List.of(new Horario());
        when(horarioRepositoryPort.findByCursoId(1L)).thenReturn(horarios);

        List<Horario> result = horarioService.getHorariosByCurso(1L);

        assertEquals(1, result.size());
        verify(horarioRepositoryPort).findByCursoId(1L);
    }

    @Test
    void getHorariosByDia_delegatesToPort() {
        List<Horario> horarios = List.of(new Horario(), new Horario(), new Horario());
        when(horarioRepositoryPort.findByDia(2)).thenReturn(horarios);

        List<Horario> result = horarioService.getHorariosByDia(2);

        assertEquals(3, result.size());
        verify(horarioRepositoryPort).findByDia(2);
    }

    @Test
    void createHorario_savesAndReturns() {
        Curso curso = new Curso();
        curso.setId(1L);
        Horario horario = Horario.builder().curso(curso).dia(1).horaInicio("08:00").horaFin("09:00").salon("A1").build();
        when(horarioRepositoryPort.save(horario)).thenReturn(horario);

        Horario result = horarioService.createHorario(horario);

        assertSame(horario, result);
        verify(horarioRepositoryPort).save(horario);
    }

    @Test
    void updateHorario_setsIdAndSaves() {
        Horario horario = Horario.builder().dia(3).horaInicio("10:00").horaFin("11:00").build();
        when(horarioRepositoryPort.save(horario)).thenReturn(horario);

        horarioService.updateHorario(5L, horario);

        assertEquals(5L, horario.getId());
        verify(horarioRepositoryPort).save(horario);
    }

    @Test
    void deleteHorario_delegatesToPort() {
        horarioService.deleteHorario(3L);
        verify(horarioRepositoryPort).deleteById(3L);
    }
}
