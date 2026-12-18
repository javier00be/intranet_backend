package com.example.intranet_school.domain.service;

import com.example.intranet_school.domain.model.AnioLectivo;
import com.example.intranet_school.domain.ports.out.AnioLectivoRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnioLectivoServiceImplTest {

    @Mock AnioLectivoRepositoryPort anioLectivoRepositoryPort;
    @InjectMocks AnioLectivoServiceImpl service;

    @Test
    void create_setsEstadoPlanificacionAndSaves() {
        AnioLectivo input = AnioLectivo.builder().anio(2027).build();
        when(anioLectivoRepositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AnioLectivo result = service.create(input);

        assertEquals(AnioLectivo.Estado.PLANIFICACION, result.getEstado());
        verify(anioLectivoRepositoryPort).save(input);
    }

    @Test
    void activar_whenPlanificacion_activatesAndReturns() {
        AnioLectivo target = AnioLectivo.builder().id(1L).anio(2026).estado(AnioLectivo.Estado.PLANIFICACION).build();
        when(anioLectivoRepositoryPort.findById(1L)).thenReturn(Optional.of(target));
        when(anioLectivoRepositoryPort.findActivo()).thenReturn(Optional.empty());
        when(anioLectivoRepositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AnioLectivo result = service.activar(1L);

        assertEquals(AnioLectivo.Estado.ACTIVO, result.getEstado());
    }

    @Test
    void activar_closesCurrentActiveFirst() {
        AnioLectivo current = AnioLectivo.builder().id(2L).anio(2025).estado(AnioLectivo.Estado.ACTIVO).build();
        AnioLectivo target = AnioLectivo.builder().id(1L).anio(2026).estado(AnioLectivo.Estado.PLANIFICACION).build();

        when(anioLectivoRepositoryPort.findById(1L)).thenReturn(Optional.of(target));
        when(anioLectivoRepositoryPort.findActivo()).thenReturn(Optional.of(current));
        when(anioLectivoRepositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.activar(1L);

        assertEquals(AnioLectivo.Estado.CERRADO, current.getEstado());
        verify(anioLectivoRepositoryPort, times(2)).save(any());
    }

    @Test
    void activar_whenAlreadyActivo_returnsWithoutChanges() {
        AnioLectivo target = AnioLectivo.builder().id(1L).anio(2026).estado(AnioLectivo.Estado.ACTIVO).build();
        when(anioLectivoRepositoryPort.findById(1L)).thenReturn(Optional.of(target));

        AnioLectivo result = service.activar(1L);

        assertEquals(AnioLectivo.Estado.ACTIVO, result.getEstado());
        verify(anioLectivoRepositoryPort, never()).save(any());
    }

    @Test
    void activar_whenCerrado_throwsException() {
        AnioLectivo target = AnioLectivo.builder().id(1L).estado(AnioLectivo.Estado.CERRADO).build();
        when(anioLectivoRepositoryPort.findById(1L)).thenReturn(Optional.of(target));

        assertThrows(IllegalStateException.class, () -> service.activar(1L));
        verify(anioLectivoRepositoryPort, never()).save(any());
    }

    @Test
    void cerrar_setsEstadoCerrado() {
        AnioLectivo target = AnioLectivo.builder().id(1L).estado(AnioLectivo.Estado.ACTIVO).build();
        when(anioLectivoRepositoryPort.findById(1L)).thenReturn(Optional.of(target));
        when(anioLectivoRepositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AnioLectivo result = service.cerrar(1L);

        assertEquals(AnioLectivo.Estado.CERRADO, result.getEstado());
    }

    @Test
    void delete_whenPlanificacion_deletesOk() {
        AnioLectivo target = AnioLectivo.builder().id(1L).estado(AnioLectivo.Estado.PLANIFICACION).build();
        when(anioLectivoRepositoryPort.findById(1L)).thenReturn(Optional.of(target));

        service.delete(1L);

        verify(anioLectivoRepositoryPort).deleteById(1L);
    }

    @Test
    void delete_whenActivo_throwsException() {
        AnioLectivo target = AnioLectivo.builder().id(1L).estado(AnioLectivo.Estado.ACTIVO).build();
        when(anioLectivoRepositoryPort.findById(1L)).thenReturn(Optional.of(target));

        assertThrows(IllegalStateException.class, () -> service.delete(1L));
        verify(anioLectivoRepositoryPort, never()).deleteById(any());
    }

    @Test
    void delete_whenCerrado_throwsException() {
        AnioLectivo target = AnioLectivo.builder().id(1L).estado(AnioLectivo.Estado.CERRADO).build();
        when(anioLectivoRepositoryPort.findById(1L)).thenReturn(Optional.of(target));

        assertThrows(IllegalStateException.class, () -> service.delete(1L));
    }

    @Test
    void getAll_delegatesToPort() {
        when(anioLectivoRepositoryPort.findAll()).thenReturn(List.of(new AnioLectivo(), new AnioLectivo()));

        assertEquals(2, service.getAll().size());
    }

    @Test
    void getActivo_delegatesToPort() {
        AnioLectivo activo = AnioLectivo.builder().id(1L).estado(AnioLectivo.Estado.ACTIVO).build();
        when(anioLectivoRepositoryPort.findActivo()).thenReturn(Optional.of(activo));

        assertTrue(service.getActivo().isPresent());
    }
}
