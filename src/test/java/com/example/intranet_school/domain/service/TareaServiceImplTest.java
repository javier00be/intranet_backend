package com.example.intranet_school.domain.service;

import com.example.intranet_school.domain.model.Tarea;
import com.example.intranet_school.domain.ports.out.TareaRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TareaServiceImplTest {

    @Mock TareaRepositoryPort tareaRepositoryPort;
    @InjectMocks TareaServiceImpl tareaService;

    @Test
    void getByCursoId_delegatesToPort() {
        List<Tarea> tareas = List.of(new Tarea(), new Tarea());
        when(tareaRepositoryPort.findByCursoId(1L)).thenReturn(tareas);

        List<Tarea> result = tareaService.getByCursoId(1L);

        assertEquals(2, result.size());
        verify(tareaRepositoryPort).findByCursoId(1L);
    }

    @Test
    void getByCursoId_emptyResult_returnsEmpty() {
        when(tareaRepositoryPort.findByCursoId(99L)).thenReturn(List.of());

        List<Tarea> result = tareaService.getByCursoId(99L);

        assertTrue(result.isEmpty());
    }

    @Test
    void save_persistsAndReturnsTarea() {
        Tarea tarea = new Tarea();
        when(tareaRepositoryPort.save(tarea)).thenReturn(tarea);

        Tarea result = tareaService.save(tarea);

        assertSame(tarea, result);
        verify(tareaRepositoryPort).save(tarea);
    }

    @Test
    void deleteById_delegatesToPort() {
        tareaService.deleteById(4L);
        verify(tareaRepositoryPort).deleteById(4L);
    }
}
