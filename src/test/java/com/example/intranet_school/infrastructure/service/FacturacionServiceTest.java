package com.example.intranet_school.infrastructure.service;

import com.example.intranet_school.application.dto.ComprobanteDTO;
import com.example.intranet_school.application.dto.EmitirComprobanteRequest;
import com.example.intranet_school.application.dto.PagoPorFacturarDTO;
import com.example.intranet_school.domain.model.*;
import com.example.intranet_school.domain.ports.in.EstudianteUseCase;
import com.example.intranet_school.domain.ports.in.MatriculaUseCase;
import com.example.intranet_school.domain.ports.out.MensualidadRepositoryPort;
import com.example.intranet_school.domain.ports.out.PadreRepositoryPort;
import com.example.intranet_school.infrastructure.adapter.persistence.entity.ComprobanteEntity;
import com.example.intranet_school.infrastructure.adapter.persistence.repository.ComprobanteJpaRepository;
import com.example.intranet_school.infrastructure.facturacion.ProveedorFacturacion;
import com.example.intranet_school.infrastructure.facturacion.ProveedorSimulado;
import com.example.intranet_school.infrastructure.facturacion.ResultadoEmision;
import com.example.intranet_school.infrastructure.facturacion.SolicitudComprobante;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.*;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FacturacionServiceTest {

    private final ComprobanteJpaRepository repo = mock(ComprobanteJpaRepository.class);
    private final MatriculaUseCase matriculas = mock(MatriculaUseCase.class);
    private final MensualidadRepositoryPort mensualidades = mock(MensualidadRepositoryPort.class);
    private final EstudianteUseCase estudiantes = mock(EstudianteUseCase.class);
    private final PadreRepositoryPort padres = mock(PadreRepositoryPort.class);
    private final Clock reloj = Clock.fixed(Instant.parse("2026-04-20T15:00:00Z"), ZoneId.of("America/Lima"));
    private Estudiante sofia;
    private Matricula matricula;

    private FacturacionService service(ProveedorFacturacion proveedor) {
        return new FacturacionService(repo, matriculas, mensualidades, estudiantes, padres, proveedor, reloj,
                "B001", "F001", "EXONERADO");
    }

    @BeforeEach
    void setUp() {
        sofia = Estudiante.builder().id(1L)
                .usuario(Usuario.builder().id(8L).nombre("Sofía").apellido("Pérez").build()).build();
        matricula = Matricula.builder().id(1L).estudiante(sofia).año(2026)
                .estadoPago(Matricula.EstadoPago.PAGADO).montoMatricula(200.0).build();
        when(matriculas.getMatriculaById(1L)).thenReturn(Optional.of(matricula));
        when(repo.findByOrigenTipoAndOrigenId(any(), any())).thenReturn(List.of());
        when(repo.ultimoNumero("B001")).thenReturn(4);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private EmitirComprobanteRequest boletaConDni() {
        return EmitirComprobanteRequest.builder().tipo("BOLETA").origenTipo("MATRICULA").origenId(1L)
                .clienteTipoDocumento("1").clienteNumeroDocumento("43210001").clienteNombre("Roberto Pérez").build();
    }

    @Test
    void emiteBoletaSimuladaConElNumeroSiguiente() {
        ComprobanteDTO c = service(new ProveedorSimulado()).emitir(boletaConDni(), "director@horizonte.demo");

        assertEquals("B001-00000005", c.getNumeroCompleto());
        assertEquals("SIMULADO", c.getEstado());
        assertTrue(c.isSimulado());
        assertEquals("ROBERTO PÉREZ", c.getClienteNombre());
        assertEquals("Matrícula 2026 - Sofía Pérez", c.getDescripcion());
        assertEquals(0.0, c.getIgv());
        assertEquals(LocalDate.of(2026, 4, 20), c.getFechaEmision());
    }

    @Test
    void enviaAlProveedorLosDatosDelPago() {
        ProveedorFacturacion proveedor = mock(ProveedorFacturacion.class);
        when(proveedor.nombre()).thenReturn("APISUNAT");
        when(proveedor.emitir(any())).thenReturn(new ResultadoEmision(null, false, "Pendiente", "pdf", "xml", "h"));

        ComprobanteDTO c = service(proveedor).emitir(boletaConDni(), "director");

        ArgumentCaptor<SolicitudComprobante> captor = ArgumentCaptor.forClass(SolicitudComprobante.class);
        verify(proveedor).emitir(captor.capture());
        assertFalse(captor.getValue().factura());
        assertEquals(5, captor.getValue().numero());
        assertEquals(200.0, captor.getValue().total());
        assertEquals("PENDIENTE", c.getEstado());
        assertEquals("pdf", c.getEnlacePdf());
    }

    @Test
    void noEmiteDosVecesPorElMismoPago() {
        ComprobanteEntity existente = ComprobanteEntity.builder().estado(ComprobanteEntity.Estado.SIMULADO).build();
        when(repo.findByOrigenTipoAndOrigenId(ComprobanteEntity.Origen.MATRICULA, 1L)).thenReturn(List.of(existente));

        var e = assertThrows(IllegalStateException.class, () -> service(new ProveedorSimulado()).emitir(boletaConDni(), "d"));
        assertTrue(e.getMessage().contains("ya tiene"));
    }

    @Test
    void permiteEmitirDeNuevoSiElAnteriorFueAnulado() {
        ComprobanteEntity anulado = ComprobanteEntity.builder().estado(ComprobanteEntity.Estado.ANULADO).build();
        when(repo.findByOrigenTipoAndOrigenId(ComprobanteEntity.Origen.MATRICULA, 1L)).thenReturn(List.of(anulado));

        assertNotNull(service(new ProveedorSimulado()).emitir(boletaConDni(), "d"));
    }

    @Test
    void soloFacturaPagosCobrados() {
        matricula.setEstadoPago(Matricula.EstadoPago.PENDIENTE);
        assertThrows(IllegalStateException.class, () -> service(new ProveedorSimulado()).emitir(boletaConDni(), "d"));
    }

    @Test
    void laFacturaExigeRucYDireccion() {
        FacturacionService s = service(new ProveedorSimulado());
        EmitirComprobanteRequest conDni = boletaConDni();
        conDni.setTipo("FACTURA");
        assertThrows(IllegalArgumentException.class, () -> s.emitir(conDni, "d"));

        EmitirComprobanteRequest sinDireccion = EmitirComprobanteRequest.builder().tipo("FACTURA")
                .origenTipo("MATRICULA").origenId(1L).clienteTipoDocumento("6")
                .clienteNumeroDocumento("20123456789").clienteNombre("Empresa SAC").build();
        assertThrows(IllegalArgumentException.class, () -> s.emitir(sinDireccion, "d"));

        sinDireccion.setClienteDireccion("Av. Lima 123");
        when(repo.ultimoNumero("F001")).thenReturn(0);
        assertEquals("F001-00000001", s.emitir(sinDireccion, "d").getNumeroCompleto());
    }

    @Test
    void boletaSinDocumentoSoloPorMenosDe700() {
        FacturacionService s = service(new ProveedorSimulado());
        EmitirComprobanteRequest sinDoc = EmitirComprobanteRequest.builder().tipo("BOLETA")
                .origenTipo("MATRICULA").origenId(1L).clienteTipoDocumento("-").build();
        assertEquals("CLIENTE VARIOS", s.emitir(sinDoc, "d").getClienteNombre());

        matricula.setMontoMatricula(800.0);
        assertThrows(IllegalArgumentException.class, () -> s.emitir(sinDoc, "d"));
    }

    @Test
    void noAnulaPasadosSieteDias() {
        ComprobanteEntity viejo = ComprobanteEntity.builder().id(9L).tipo(ComprobanteEntity.Tipo.BOLETA)
                .serie("B001").numero(1).estado(ComprobanteEntity.Estado.SIMULADO)
                .fechaEmision(LocalDate.of(2026, 4, 1)).build();
        when(repo.findById(9L)).thenReturn(Optional.of(viejo));

        var e = assertThrows(IllegalStateException.class, () -> service(new ProveedorSimulado()).anular(9L, "Error"));
        assertTrue(e.getMessage().contains("nota de crédito"));
    }

    @Test
    void anulaDentroDelPlazo() {
        ComprobanteEntity reciente = ComprobanteEntity.builder().id(9L).tipo(ComprobanteEntity.Tipo.BOLETA)
                .serie("B001").numero(1).estado(ComprobanteEntity.Estado.SIMULADO)
                .origenTipo(ComprobanteEntity.Origen.MATRICULA).proveedor("SIMULADO")
                .fechaEmision(LocalDate.of(2026, 4, 18)).build();
        when(repo.findById(9L)).thenReturn(Optional.of(reciente));

        ComprobanteDTO c = service(new ProveedorSimulado()).anular(9L, "Datos del cliente errados");
        assertEquals("ANULADO", c.getEstado());
        assertEquals("Datos del cliente errados", c.getMotivoAnulacion());
    }

    @Test
    void listaLosPagosCobradosSinComprobanteConElPadreSugerido() {
        Padre padre = new Padre();
        padre.setDni("43210001");
        padre.setActivo(true);
        padre.setUsuario(Usuario.builder().nombre("Roberto").apellido("Pérez").apellidoMaterno("Huanca")
                .email("r.perez@horizonte.demo").build());
        when(padres.findByHijoId(1L)).thenReturn(List.of(padre));
        when(matriculas.getAllMatriculas()).thenReturn(List.of(matricula));
        Mensualidad pagada = new Mensualidad();
        pagada.setId(7L);
        pagada.setMatricula(matricula);
        pagada.setMes(Mensualidad.Mes.MARZO);
        pagada.setAño(2026);
        pagada.setMonto(150.0);
        pagada.setEstadoPago(Mensualidad.EstadoPago.PAGADO);
        Mensualidad pendiente = new Mensualidad();
        pendiente.setId(8L);
        pendiente.setMatricula(matricula);
        pendiente.setEstadoPago(Mensualidad.EstadoPago.PENDIENTE);
        when(mensualidades.findAll()).thenReturn(List.of(pagada, pendiente));
        ComprobanteEntity yaFacturada = ComprobanteEntity.builder().origenTipo(ComprobanteEntity.Origen.MATRICULA)
                .origenId(1L).estado(ComprobanteEntity.Estado.SIMULADO).build();
        when(repo.findAll()).thenReturn(List.of(yaFacturada));

        List<PagoPorFacturarDTO> lista = service(new ProveedorSimulado()).porFacturar();

        assertEquals(1, lista.size());
        PagoPorFacturarDTO p = lista.get(0);
        assertEquals("PENSION", p.getOrigenTipo());
        assertEquals("Pensión de Marzo 2026 - Sofía Pérez", p.getConcepto());
        assertEquals("1", p.getSugeridoTipoDocumento());
        assertEquals("Roberto Pérez Huanca", p.getSugeridoNombre());
    }
}
