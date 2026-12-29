package com.example.intranet_school.infrastructure.service;

import com.example.intranet_school.domain.model.*;
import com.example.intranet_school.domain.ports.in.CalificacionUseCase;
import com.example.intranet_school.domain.ports.in.CursoUseCase;
import com.example.intranet_school.domain.ports.in.EstudianteUseCase;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SiagieExportServiceTest {

    @Test
    void promedioRedondeaComoEnLasActas() {
        assertEquals(15, SiagieExportService.promedio(List.of(14.0, 15.0)));   // 14,5 sube a 15
        assertEquals(14, SiagieExportService.promedio(List.of(14.0, 14.0, 15.0)));
        assertNull(SiagieExportService.promedio(List.of()));
    }

    @Test
    void equivalenciaLiteral() {
        assertEquals("AD", SiagieExportService.literal(18));
        assertEquals("A", SiagieExportService.literal(14));
        assertEquals("B", SiagieExportService.literal(11));
        assertEquals("C", SiagieExportService.literal(10));
    }

    @Test
    void armaUnaFilaPorAlumnoOrdenadaPorApellidosYSoloConNotasDelPeriodo() {
        EstudianteUseCase est = mock(EstudianteUseCase.class);
        CursoUseCase cur = mock(CursoUseCase.class);
        CalificacionUseCase cal = mock(CalificacionUseCase.class);
        Estudiante sofia = Estudiante.builder().id(1L).dni("75100001")
                .usuario(Usuario.builder().nombre("Sofía").apellido("Pérez").apellidoMaterno("Vargas").build()).build();
        Estudiante ana = Estudiante.builder().id(2L).dni("75100009")
                .usuario(Usuario.builder().nombre("Ana").apellido("Alva").apellidoMaterno("Ruiz").build()).build();
        Curso mate = Curso.builder().id(7L).nombre("Matemática").activo(true).build();
        when(est.getByNivelGradoAndSeccion(Estudiante.NivelEducativo.PRIMARIA, 1, "A")).thenReturn(List.of(sofia, ana));
        when(cur.getCursosByNivelAndGrado(Estudiante.NivelEducativo.PRIMARIA, 1)).thenReturn(List.of(mate));
        when(cal.getByEstudianteId(1L)).thenReturn(List.of(
                nota(mate, 18.0, "2026-04-10"), nota(mate, 17.0, "2026-04-20"), nota(mate, 5.0, "2026-08-01")));
        when(cal.getByEstudianteId(2L)).thenReturn(List.of());

        String csv = new String(new SiagieExportService(est, cur, cal).exportarCsv(
                new SiagieExportService.Filtro(Estudiante.NivelEducativo.PRIMARIA, 1, "a",
                        LocalDate.of(2026, 3, 1), LocalDate.of(2026, 5, 15), "I Bimestre"),
                "Colegio Horizonte"), StandardCharsets.UTF_8);

        assertTrue(csv.startsWith("\uFEFF"));
        assertTrue(csv.contains("N°,DNI,Apellidos y nombres,Matemática,Matemática (literal)"));
        int posAna = csv.indexOf("ALVA RUIZ, ANA");
        int posSofia = csv.indexOf("\"PÉREZ VARGAS, SOFÍA\"");
        assertTrue(posAna > 0 && posSofia > posAna, "ordenado por apellidos");
        assertTrue(csv.contains("\"PÉREZ VARGAS, SOFÍA\",18,AD"), "promedio 17,5 -> 18, sin la nota de agosto");
    }

    private Calificacion nota(Curso c, double v, String fecha) {
        Calificacion n = new Calificacion();
        n.setCurso(c); n.setValor(v); n.setFecha(LocalDate.parse(fecha).atStartOfDay());
        return n;
    }
}
