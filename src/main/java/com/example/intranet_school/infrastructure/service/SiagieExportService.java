package com.example.intranet_school.infrastructure.service;

import com.example.intranet_school.domain.model.Calificacion;
import com.example.intranet_school.domain.model.Curso;
import com.example.intranet_school.domain.model.Estudiante;
import com.example.intranet_school.domain.ports.in.CalificacionUseCase;
import com.example.intranet_school.domain.ports.in.CursoUseCase;
import com.example.intranet_school.domain.ports.in.EstudianteUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

/**
 * Exporta las notas de una sección para pasarlas al SIAGIE: una fila por estudiante (ordenados por
 * apellidos, como en el SIAGIE) y, por cada curso, el promedio del periodo en escala vigesimal y su
 * equivalente literal (AD, A, B, C). Sale en CSV con BOM para que Excel lo abra con tildes.
 */
@Service
@RequiredArgsConstructor
public class SiagieExportService {

    private final EstudianteUseCase estudianteUseCase;
    private final CursoUseCase cursoUseCase;
    private final CalificacionUseCase calificacionUseCase;

    public record Filtro(Estudiante.NivelEducativo nivel, Integer grado, String seccion,
                         LocalDate desde, LocalDate hasta, String periodo) {}

    public byte[] exportarCsv(Filtro f, String institucion) {
        List<Estudiante> alumnos = (f.seccion() == null || f.seccion().isBlank()
                ? estudianteUseCase.getByNivelAndGrado(f.nivel(), f.grado())
                : estudianteUseCase.getByNivelGradoAndSeccion(f.nivel(), f.grado(), f.seccion().trim().toUpperCase()))
                .stream()
                .sorted(Comparator.comparing(SiagieExportService::apellidosYNombres))
                .toList();
        List<Curso> cursos = cursoUseCase.getCursosByNivelAndGrado(f.nivel(), f.grado()).stream()
                .filter(Curso::isActivo)
                .sorted(Comparator.comparing(Curso::getNombre))
                .toList();

        StringBuilder sb = new StringBuilder("\uFEFF");
        linea(sb, "Institución", institucion);
        linea(sb, "Nivel", nombreNivel(f.nivel()), "Grado", f.grado() + "°",
                "Sección", f.seccion() == null || f.seccion().isBlank() ? "Todas" : f.seccion().toUpperCase());
        linea(sb, "Periodo", f.periodo() == null ? "Todo el año" : f.periodo());
        linea(sb, "Escala", "Vigesimal (0 a 20) y literal: AD 18-20, A 14-17, B 11-13, C 0-10");
        sb.append("\r\n");

        List<String> cabecera = new ArrayList<>(List.of("N°", "DNI", "Apellidos y nombres"));
        for (Curso c : cursos) {
            cabecera.add(c.getNombre());
            cabecera.add(c.getNombre() + " (literal)");
        }
        linea(sb, cabecera.toArray(String[]::new));

        int n = 1;
        for (Estudiante e : alumnos) {
            List<Calificacion> notas = calificacionUseCase.getByEstudianteId(e.getId()).stream()
                    .filter(c -> enRango(c, f.desde(), f.hasta()))
                    .toList();
            List<String> fila = new ArrayList<>(List.of(String.valueOf(n++), Objects.toString(e.getDni(), ""),
                    apellidosYNombres(e)));
            for (Curso c : cursos) {
                Integer promedio = promedio(notas.stream()
                        .filter(nota -> nota.getCurso() != null && c.getId().equals(nota.getCurso().getId()))
                        .map(Calificacion::getValor).filter(Objects::nonNull).toList());
                fila.add(promedio == null ? "" : String.format("%02d", promedio));
                fila.add(promedio == null ? "" : literal(promedio));
            }
            linea(sb, fila.toArray(String[]::new));
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /** Promedio redondeado al entero: 0,5 o más sube (como se redondea en las actas). */
    static Integer promedio(List<Double> valores) {
        if (valores.isEmpty()) return null;
        double avg = valores.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        return BigDecimal.valueOf(avg).setScale(0, RoundingMode.HALF_UP).intValue();
    }

    static String literal(int nota) {
        if (nota >= 18) return "AD";
        if (nota >= 14) return "A";
        if (nota >= 11) return "B";
        return "C";
    }

    static String apellidosYNombres(Estudiante e) {
        if (e.getUsuario() == null) return "";
        String apellidos = (Objects.toString(e.getUsuario().getApellido(), "") + " "
                + Objects.toString(e.getUsuario().getApellidoMaterno(), "")).trim();
        return (apellidos + ", " + Objects.toString(e.getUsuario().getNombre(), "")).toUpperCase(Locale.ROOT);
    }

    private static boolean enRango(Calificacion c, LocalDate desde, LocalDate hasta) {
        if (c.getFecha() == null) return desde == null && hasta == null;
        LocalDate d = c.getFecha().toLocalDate();
        return (desde == null || !d.isBefore(desde)) && (hasta == null || !d.isAfter(hasta));
    }

    private static String nombreNivel(Estudiante.NivelEducativo n) {
        return n == null ? "" : n.name().charAt(0) + n.name().substring(1).toLowerCase(Locale.ROOT);
    }

    private static void linea(StringBuilder sb, String... celdas) {
        for (int i = 0; i < celdas.length; i++) {
            if (i > 0) sb.append(',');
            String v = celdas[i] == null ? "" : celdas[i];
            // Evita que Excel interprete una celda como fórmula
            if (!v.isEmpty() && "=+-@".indexOf(v.charAt(0)) >= 0) v = "'" + v;
            if (v.contains(",") || v.contains("\"") || v.contains("\n")) v = "\"" + v.replace("\"", "\"\"") + "\"";
            sb.append(v);
        }
        sb.append("\r\n");
    }
}
