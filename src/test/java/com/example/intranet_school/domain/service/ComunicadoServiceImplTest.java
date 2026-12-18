package com.example.intranet_school.domain.service;

import com.example.intranet_school.domain.model.Comunicado;
import com.example.intranet_school.domain.ports.out.ComunicadoRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComunicadoServiceImplTest {

    @Mock ComunicadoRepositoryPort comunicadoRepositoryPort;
    @InjectMocks ComunicadoServiceImpl comunicadoService;

    @Test
    void getAll_delegatesToPort() {
        List<Comunicado> comunicados = List.of(new Comunicado(), new Comunicado());
        when(comunicadoRepositoryPort.findAll()).thenReturn(comunicados);

        List<Comunicado> result = comunicadoService.getAll();

        assertEquals(2, result.size());
        verify(comunicadoRepositoryPort).findAll();
    }

    @Test
    void getForRole_padre_queriesTodosAndPadres() {
        comunicadoService.getForRole("PADRE");

        ArgumentCaptor<List<Comunicado.Audiencia>> captor = ArgumentCaptor.forClass(List.class);
        verify(comunicadoRepositoryPort).findByAudiencias(captor.capture());
        assertTrue(captor.getValue().contains(Comunicado.Audiencia.TODOS));
        assertTrue(captor.getValue().contains(Comunicado.Audiencia.PADRES));
    }

    @Test
    void getForRole_profesor_queriesTodosAndProfesores() {
        comunicadoService.getForRole("PROFESOR");

        ArgumentCaptor<List<Comunicado.Audiencia>> captor = ArgumentCaptor.forClass(List.class);
        verify(comunicadoRepositoryPort).findByAudiencias(captor.capture());
        assertTrue(captor.getValue().contains(Comunicado.Audiencia.TODOS));
        assertTrue(captor.getValue().contains(Comunicado.Audiencia.PROFESORES));
    }

    @Test
    void getForRole_estudiante_queriesTodosAndEstudiantes() {
        comunicadoService.getForRole("ESTUDIANTE");

        ArgumentCaptor<List<Comunicado.Audiencia>> captor = ArgumentCaptor.forClass(List.class);
        verify(comunicadoRepositoryPort).findByAudiencias(captor.capture());
        assertTrue(captor.getValue().contains(Comunicado.Audiencia.TODOS));
        assertTrue(captor.getValue().contains(Comunicado.Audiencia.ESTUDIANTES));
    }

    @Test
    void getForRole_director_queriesBothTodos() {
        comunicadoService.getForRole("DIRECTOR");

        ArgumentCaptor<List<Comunicado.Audiencia>> captor = ArgumentCaptor.forClass(List.class);
        verify(comunicadoRepositoryPort).findByAudiencias(captor.capture());
        assertTrue(captor.getValue().contains(Comunicado.Audiencia.TODOS));
    }

    @Test
    void create_savesAndReturns() {
        Comunicado comunicado = Comunicado.builder().titulo("Aviso").build();
        when(comunicadoRepositoryPort.save(comunicado)).thenReturn(comunicado);

        Comunicado result = comunicadoService.create(comunicado);

        assertSame(comunicado, result);
        verify(comunicadoRepositoryPort).save(comunicado);
    }

    @Test
    void update_whenExists_setsIdAndSaves() {
        Comunicado existing = Comunicado.builder().id(1L).titulo("Viejo").build();
        Comunicado updated = Comunicado.builder().titulo("Nuevo").build();

        when(comunicadoRepositoryPort.findById(1L)).thenReturn(Optional.of(existing));
        when(comunicadoRepositoryPort.save(updated)).thenReturn(updated);

        comunicadoService.update(1L, updated);

        assertEquals(1L, updated.getId());
        verify(comunicadoRepositoryPort).save(updated);
    }

    @Test
    void update_whenNotExists_throwsRuntimeException() {
        when(comunicadoRepositoryPort.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> comunicadoService.update(99L, new Comunicado()));
        verify(comunicadoRepositoryPort, never()).save(any());
    }

    @Test
    void delete_delegatesToPort() {
        comunicadoService.delete(5L);
        verify(comunicadoRepositoryPort).deleteById(5L);
    }
}
