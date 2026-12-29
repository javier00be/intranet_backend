package com.example.intranet_school.infrastructure.service;

import com.example.intranet_school.application.dto.EstadoCuentaDTO;
import com.example.intranet_school.domain.event.RecordatorioPensionEvent;
import com.example.intranet_school.domain.model.*;
import com.example.intranet_school.domain.ports.in.EstudianteUseCase;
import com.example.intranet_school.domain.ports.in.MatriculaUseCase;
import com.example.intranet_school.domain.ports.in.MensualidadUseCase;
import com.example.intranet_school.domain.ports.out.EventPublisherPort;
import com.example.intranet_school.domain.ports.out.PadreRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EstadoCuentaServiceTest {

    private final EstudianteUseCase estudiantes = mock(EstudianteUseCase.class);
    private final MatriculaUseCase matriculas = mock(MatriculaUseCase.class);
    private final MensualidadUseCase mensualidades = mock(MensualidadUseCase.class);
    private final PadreRepositoryPort padres = mock(PadreRepositoryPort.class);
    private final EventPublisherPort eventos = mock(EventPublisherPort.class);
    // "Hoy" fijo: 20 de abril de 2026 en Lima
    private final Clock reloj = Clock.fixed(Instant.parse("2026-04-20T15:00:00Z"), ZoneId.of("America/Lima"));
    private EstadoCuentaService service;
    private Estudiante diego;

    @BeforeEach
    void setUp() {
        service = new EstadoCuentaService(estudiantes, matriculas, mensualidades, padres, eventos, reloj);
        diego = Estudiante.builder().id(2L).grado(3).seccion("A").nivel(Estudiante.NivelEducativo.PRIMARIA)
                .usuario(Usuario.builder().id(9L).nombre("Diego").apellido("Pérez").build()).build();
        Matricula m = Matricula.builder().id(1L).estudiante(diego).año(2026)
                .estadoPago(Matricula.EstadoPago.PAGADO).montoMatricula(200.0).build();
        when(estudiantes.getEstudianteById(2L)).thenReturn(Optional.of(diego));
        when(estudiantes.getAllEstudiantes()).thenReturn(List.of(diego));
        when(matriculas.getAllMatriculas()).thenReturn(List.of(m));
        when(mensualidades.getByEstudiante(2L)).thenReturn(List.of(
                pension(10L, Mensualidad.Mes.MARZO, Mensualidad.EstadoPago.PAGADO, "2026-03-15"),
                pension(11L, Mensualidad.Mes.ABRIL, Mensualidad.EstadoPago.PENDIENTE, "2026-04-15"),
                pension(12L, Mensualidad.Mes.MAYO, Mensualidad.EstadoPago.PENDIENTE, "2026-05-15"),
                pension(13L, Mensualidad.Mes.JUNIO, Mensualidad.EstadoPago.EN_REVISION, "2026-06-15")));
    }

    private Mensualidad pension(Long id, Mensualidad.Mes mes, Mensualidad.EstadoPago estado, String vence) {
        Mensualidad me = new Mensualidad();
        me.setId(id); me.setMes(mes); me.setAño(2026); me.setMonto(150.0);
        me.setEstadoPago(estado); me.setFechaVencimiento(LocalDate.parse(vence));
        return me;
    }

    @Test
    void separaLoPagadoLoPendienteYLoVencido() {
        EstadoCuentaDTO ec = service.estadoDe(2L).orElseThrow();
        assertEquals(5, ec.getMovimientos().size());          // matrícula + 4 pensiones
        assertEquals(350.0, ec.getTotalPagado());               // matrícula 200 + marzo 150
        assertEquals(150.0, ec.getTotalVencido());              // abril venció el 15
        assertEquals(150.0, ec.getTotalPendiente());            // mayo aún no vence
        assertEquals(150.0, ec.getTotalEnRevision());           // junio con comprobante
        assertEquals(1, ec.getCuotasVencidas());
        assertEquals(LocalDate.of(2026, 5, 15), ec.getProximoVencimiento());
        assertEquals("Pensión de abril 2026", ec.getMovimientos().get(2).getConcepto());
    }

    @Test
    void elRecordatorioLlegaSoloALosPadresActivos() {
        Padre activo = Padre.builder().id(1L).activo(true).usuario(Usuario.builder().id(5L).build()).build();
        Padre inactivo = Padre.builder().id(2L).activo(false).usuario(Usuario.builder().id(6L).build()).build();
        when(padres.findByHijoId(2L)).thenReturn(List.of(activo, inactivo));

        Map<String, Integer> r = service.enviarRecordatorios(List.of());

        assertEquals(1, r.get("estudiantes"));
        assertEquals(1, r.get("familias"));
        ArgumentCaptor<Object> evento = ArgumentCaptor.forClass(Object.class);
        verify(eventos).publish(evento.capture());
        RecordatorioPensionEvent e = (RecordatorioPensionEvent) evento.getValue();
        assertEquals(List.of(5L), e.usuariosPadres());
        assertEquals(300.0, e.deuda());
        assertTrue(e.mensaje().contains("Diego Pérez"));
        assertTrue(e.mensaje().contains("vencida"));
    }

    @Test
    void sinDeudaNoSeEnviaNada() {
        when(mensualidades.getByEstudiante(2L)).thenReturn(List.of(
                pension(10L, Mensualidad.Mes.MARZO, Mensualidad.EstadoPago.PAGADO, "2026-03-15")));
        Map<String, Integer> r = service.enviarRecordatorios(List.of(2L));
        assertEquals(0, r.get("estudiantes"));
        verifyNoInteractions(eventos);
    }
}
