package com.example.intranet_school.domain.service;

import com.example.intranet_school.domain.model.Asistencia;
import com.example.intranet_school.domain.ports.out.AsistenciaRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AsistenciaServiceImplTest {

    @Mock AsistenciaRepositoryPort asistenciaRepositoryPort;
    @InjectMocks AsistenciaServiceImpl asistenciaService;

    @Test
    void getByEstudianteId_delegatesToPort() {
        List<Asistencia> asistencias = List.of(new Asistencia(), new Asistencia());
        when(asistenciaRepositoryPort.findByEstudianteId(1L)).thenReturn(asistencias);

        List<Asistencia> result = asistenciaService.getByEstudianteId(1L);

        assertEquals(2, result.size());
        verify(asistenciaRepositoryPort).findByEstudianteId(1L);
    }

    @Test
    void getByCursoId_delegatesToPort() {
        List<Asistencia> asistencias = List.of(new Asistencia());
        when(asistenciaRepositoryPort.findByCursoId(2L)).thenReturn(asistencias);

        List<Asistencia> result = asistenciaService.getByCursoId(2L);

        assertEquals(1, result.size());
        verify(asistenciaRepositoryPort).findByCursoId(2L);
    }

    @Test
    void saveAll_persistsAllAndReturns() {
        List<Asistencia> asistencias = List.of(new Asistencia(), new Asistencia(), new Asistencia());
        when(asistenciaRepositoryPort.saveAll(asistencias)).thenReturn(asistencias);

        List<Asistencia> result = asistenciaService.saveAll(asistencias);

        assertEquals(3, result.size());
        verify(asistenciaRepositoryPort).saveAll(asistencias);
    }

    @Test
    void saveAll_emptyList_delegatesEmpty() {
        when(asistenciaRepositoryPort.saveAll(List.of())).thenReturn(List.of());

        List<Asistencia> result = asistenciaService.saveAll(List.of());

        assertTrue(result.isEmpty());
        verify(asistenciaRepositoryPort).saveAll(List.of());
    }
}
