package com.example.intranet_school.domain.service;

import com.example.intranet_school.application.dto.AlumnoMatriculaRequest;
import com.example.intranet_school.application.dto.MatriculaCreateRequest;
import com.example.intranet_school.application.dto.RematriculaRequest;
import com.example.intranet_school.domain.model.Estudiante;
import com.example.intranet_school.domain.model.Matricula;
import com.example.intranet_school.domain.model.Usuario;
import com.example.intranet_school.domain.ports.out.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatriculaServiceImplTest {

    @Mock MatriculaRepositoryPort matriculaRepositoryPort;
    @Mock EstudianteRepositoryPort estudianteRepositoryPort;
    @Mock PadreRepositoryPort padreRepositoryPort;
    @Mock UsuarioRepositoryPort usuarioRepositoryPort;
    @Mock PasswordEncryptorPort passwordEncryptorPort;
    @Mock MensualidadRepositoryPort mensualidadRepositoryPort;
    @InjectMocks MatriculaServiceImpl service;

    private Estudiante alumnoDe2025() {
        return Estudiante.builder()
                .id(10L)
                .usuario(Usuario.builder().id(1L).email("lucia@colegio.pe").build())
                .grado(3).seccion("A").nivel(Estudiante.NivelEducativo.PRIMARIA)
                .build();
    }

    private Matricula matricula2025(Estudiante e) {
        return Matricula.builder()
                .id(100L).estudiante(e).año(2025).grado(3)
                .nivel(Matricula.NivelEducativo.PRIMARIA)
                .estado(Matricula.Estado.ACTIVA)
                .build();
    }

    private RematriculaRequest pedido2026() {
        return RematriculaRequest.builder()
                .estudianteId(10L).anio(2026).nivel("PRIMARIA").grado(4)
                .montoMatricula(300.0).montoMensualidad(250.0)
                .build();
    }

    @Test
    void rematricular_reutilizaElMismoAlumnoYSoloCambiaElGrado() {
        Estudiante alumno = alumnoDe2025();
        Matricula anterior = matricula2025(alumno);
        when(estudianteRepositoryPort.findById(10L)).thenReturn(Optional.of(alumno));
        when(matriculaRepositoryPort.findByEstudianteId(10L)).thenReturn(new ArrayList<>(List.of(anterior)));
        when(estudianteRepositoryPort.save(any(Estudiante.class))).thenAnswer(i -> i.getArgument(0));
        when(matriculaRepositoryPort.save(any(Matricula.class))).thenAnswer(i -> i.getArgument(0));

        Matricula nueva = service.rematricular(pedido2026());

        // Misma cuenta: no se crea usuario ni estudiante
        verify(usuarioRepositoryPort, never()).save(any());
        assertSame(alumno, nueva.getEstudiante());
        assertEquals(10L, nueva.getEstudiante().getId());

        // Nuevo grado, misma sección
        assertEquals(4, alumno.getGrado());
        assertEquals("A", alumno.getSeccion());
        assertEquals(2026, nueva.getAño());
        assertEquals(4, nueva.getGrado());
        assertEquals(Matricula.Estado.ACTIVA, nueva.getEstado());
        assertEquals(Matricula.EstadoPago.PENDIENTE, nueva.getEstadoPago());
        assertEquals(15, nueva.getDiaPago());

        // La matrícula anterior queda finalizada
        assertEquals(Matricula.Estado.FINALIZADA, anterior.getEstado());
    }

    @Test
    void rematricular_pasaDePrimariaASecundaria() {
        Estudiante alumno = alumnoDe2025();
        alumno.setGrado(6);
        when(estudianteRepositoryPort.findById(10L)).thenReturn(Optional.of(alumno));
        when(matriculaRepositoryPort.findByEstudianteId(10L)).thenReturn(List.of());
        when(estudianteRepositoryPort.save(any(Estudiante.class))).thenAnswer(i -> i.getArgument(0));
        when(matriculaRepositoryPort.save(any(Matricula.class))).thenAnswer(i -> i.getArgument(0));

        RematriculaRequest req = pedido2026();
        req.setNivel("SECUNDARIA");
        req.setGrado(1);
        req.setSeccion("B");

        Matricula nueva = service.rematricular(req);

        assertEquals(Estudiante.NivelEducativo.SECUNDARIA, alumno.getNivel());
        assertEquals(1, alumno.getGrado());
        assertEquals("B", alumno.getSeccion());
        assertEquals(Matricula.NivelEducativo.SECUNDARIA, nueva.getNivel());
    }

    @Test
    void rematricular_siYaTieneMatriculaEseAnio_lanzaConflicto() {
        Estudiante alumno = alumnoDe2025();
        Matricula de2026 = matricula2025(alumno);
        de2026.setAño(2026);
        when(estudianteRepositoryPort.findById(10L)).thenReturn(Optional.of(alumno));
        when(matriculaRepositoryPort.findByEstudianteId(10L)).thenReturn(List.of(de2026));

        assertThrows(IllegalStateException.class, () -> service.rematricular(pedido2026()));
        verify(matriculaRepositoryPort, never()).save(any());
    }

    @Test
    void rematricular_alumnoInexistente_lanzaError() {
        when(estudianteRepositoryPort.findById(10L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.rematricular(pedido2026()));
    }

    @Test
    void crearMatriculas_conCorreoDeAlumnoExistente_rematriculaSinCrearCuenta() {
        Estudiante alumno = alumnoDe2025();
        when(usuarioRepositoryPort.existsByEmail("lucia@colegio.pe")).thenReturn(true);
        when(estudianteRepositoryPort.findByUsuarioEmail("lucia@colegio.pe")).thenReturn(Optional.of(alumno));
        when(matriculaRepositoryPort.findByEstudianteId(10L)).thenReturn(new ArrayList<>(List.of(matricula2025(alumno))));
        when(estudianteRepositoryPort.save(any(Estudiante.class))).thenAnswer(i -> i.getArgument(0));
        when(matriculaRepositoryPort.save(any(Matricula.class))).thenAnswer(i -> i.getArgument(0));

        AlumnoMatriculaRequest a = new AlumnoMatriculaRequest();
        a.setEmail("lucia@colegio.pe");
        a.setGrado(4);
        a.setNivel("PRIMARIA");
        a.setAnio(2026);
        MatriculaCreateRequest req = new MatriculaCreateRequest();
        req.setAlumnos(List.of(a));

        List<Matricula> resultado = service.crearMatriculas(req);

        assertEquals(1, resultado.size());
        assertEquals(10L, resultado.get(0).getEstudiante().getId());
        verify(usuarioRepositoryPort, never()).save(any());
        ArgumentCaptor<Matricula> captor = ArgumentCaptor.forClass(Matricula.class);
        verify(matriculaRepositoryPort, times(2)).save(captor.capture());
        assertEquals(Matricula.Estado.FINALIZADA, captor.getAllValues().get(0).getEstado());
        assertEquals(2026, captor.getAllValues().get(1).getAño());
    }

    @Test
    void crearMatriculas_conCorreoDeOtraCuentaQueNoEsAlumno_lanzaError() {
        when(usuarioRepositoryPort.existsByEmail("profe@colegio.pe")).thenReturn(true);
        when(estudianteRepositoryPort.findByUsuarioEmail("profe@colegio.pe")).thenReturn(Optional.empty());

        AlumnoMatriculaRequest a = new AlumnoMatriculaRequest();
        a.setEmail("profe@colegio.pe");
        MatriculaCreateRequest req = new MatriculaCreateRequest();
        req.setAlumnos(List.of(a));

        assertThrows(IllegalArgumentException.class, () -> service.crearMatriculas(req));
        verify(usuarioRepositoryPort, never()).save(any());
    }
}
