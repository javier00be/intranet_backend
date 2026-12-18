package com.example.intranet_school.domain.service;

import com.example.intranet_school.domain.event.PagoRegistradoEvent;
import com.example.intranet_school.domain.model.Estudiante;
import com.example.intranet_school.domain.model.Pago;
import com.example.intranet_school.domain.ports.out.EventPublisherPort;
import com.example.intranet_school.domain.ports.out.PagoRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagoServiceImplTest {

    @Mock PagoRepositoryPort pagoRepositoryPort;
    @Mock EventPublisherPort eventPublisherPort;
    @InjectMocks PagoServiceImpl pagoService;

    @Test
    void createPago_withEstudiante_publishesEvent() {
        Estudiante estudiante = new Estudiante();
        estudiante.setId(10L);

        Pago pago = Pago.builder().monto(150.0).concepto("Mensualidad").estudiante(estudiante).build();
        when(pagoRepositoryPort.save(pago)).thenReturn(pago);

        pagoService.createPago(pago);

        ArgumentCaptor<PagoRegistradoEvent> captor = ArgumentCaptor.forClass(PagoRegistradoEvent.class);
        verify(eventPublisherPort).publish(captor.capture());
        assertEquals(10L, captor.getValue().estudianteId());
        assertEquals(150.0, captor.getValue().monto());
        assertEquals("Mensualidad", captor.getValue().concepto());
    }

    @Test
    void createPago_withoutEstudiante_doesNotPublishEvent() {
        Pago pago = Pago.builder().monto(100.0).concepto("Otro").build();
        when(pagoRepositoryPort.save(pago)).thenReturn(pago);

        pagoService.createPago(pago);

        verifyNoInteractions(eventPublisherPort);
    }

    @Test
    void createPago_returnsPersistedPago() {
        Pago pago = Pago.builder().concepto("Test").build();
        when(pagoRepositoryPort.save(pago)).thenReturn(pago);

        Pago result = pagoService.createPago(pago);

        assertSame(pago, result);
    }

    @Test
    void getAllPagos_delegatesToPort() {
        List<Pago> pagos = List.of(new Pago(), new Pago());
        when(pagoRepositoryPort.findAll()).thenReturn(pagos);

        List<Pago> result = pagoService.getAllPagos();

        assertEquals(2, result.size());
        verify(pagoRepositoryPort).findAll();
    }

    @Test
    void getPagosByEstudiante_delegatesToPort() {
        List<Pago> pagos = List.of(new Pago());
        when(pagoRepositoryPort.findByEstudianteId(5L)).thenReturn(pagos);

        List<Pago> result = pagoService.getPagosByEstudiante(5L);

        assertEquals(1, result.size());
        verify(pagoRepositoryPort).findByEstudianteId(5L);
    }
}
