package com.example.intranet_school.domain.service;

import com.example.intranet_school.domain.model.Calificacion;
import com.example.intranet_school.domain.ports.out.CalificacionRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalificacionServiceImplTest {

    @Mock CalificacionRepositoryPort calificacionRepositoryPort;
    @InjectMocks CalificacionServiceImpl calificacionService;

    @Test
    void getByEstudianteId_delegatesToPort() {
        List<Calificacion> calificaciones = List.of(new Calificacion(), new Calificacion());
        when(calificacionRepositoryPort.findByEstudianteId(1L)).thenReturn(calificaciones);

        List<Calificacion> result = calificacionService.getByEstudianteId(1L);

        assertEquals(2, result.size());
        verify(calificacionRepositoryPort).findByEstudianteId(1L);
    }

    @Test
    void getByCursoId_delegatesToPort() {
        List<Calificacion> calificaciones = List.of(new Calificacion());
        when(calificacionRepositoryPort.findByCursoId(3L)).thenReturn(calificaciones);

        List<Calificacion> result = calificacionService.getByCursoId(3L);

        assertEquals(1, result.size());
        verify(calificacionRepositoryPort).findByCursoId(3L);
    }

    @Test
    void save_persistsAndReturnsCalificacion() {
        Calificacion calificacion = new Calificacion();
        calificacion.setValor(18.0);
        when(calificacionRepositoryPort.save(calificacion)).thenReturn(calificacion);

        Calificacion result = calificacionService.save(calificacion);

        assertSame(calificacion, result);
        verify(calificacionRepositoryPort).save(calificacion);
    }

    @Test
    void save_aceptaLosExtremosDeLaEscala() {
        for (double nota : new double[]{0, 11, 20}) {
            Calificacion c = new Calificacion();
            c.setValor(nota);
            when(calificacionRepositoryPort.save(c)).thenReturn(c);
            assertSame(c, calificacionService.save(c));
        }
    }

    @Test
    void save_rechazaNotasFueraDeLaEscalaODecimales() {
        for (Double nota : new Double[]{null, -1.0, 21.0, 15.5}) {
            Calificacion c = new Calificacion();
            c.setValor(nota);
            assertThrows(IllegalArgumentException.class, () -> calificacionService.save(c));
        }
        verify(calificacionRepositoryPort, never()).save(any());
    }

    @Test
    void estaAprobada_usaLaNotaMinimaDe11() {
        assertTrue(Calificacion.builder().valor(11.0).build().estaAprobada());
        assertFalse(Calificacion.builder().valor(10.0).build().estaAprobada());
    }
}
