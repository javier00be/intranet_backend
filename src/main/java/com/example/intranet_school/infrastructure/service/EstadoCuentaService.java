package com.example.intranet_school.infrastructure.service;

import com.example.intranet_school.application.dto.EstadoCuentaDTO;
import com.example.intranet_school.application.dto.EstadoCuentaDTO.Movimiento;
import com.example.intranet_school.domain.event.RecordatorioPensionEvent;
import com.example.intranet_school.domain.model.Estudiante;
import com.example.intranet_school.domain.model.Matricula;
import com.example.intranet_school.domain.model.Mensualidad;
import com.example.intranet_school.domain.model.Padre;
import com.example.intranet_school.domain.ports.in.EstudianteUseCase;
import com.example.intranet_school.domain.ports.in.MatriculaUseCase;
import com.example.intranet_school.domain.ports.in.MensualidadUseCase;
import com.example.intranet_school.domain.ports.out.EventPublisherPort;
import com.example.intranet_school.domain.ports.out.PadreRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;

/**
 * Estado de cuenta de cada estudiante (matrícula + pensiones) y recordatorios de pensión a las familias.
 * Una pensión pendiente cuya fecha de vencimiento ya pasó se muestra como VENCIDA.
 */
@Service
@RequiredArgsConstructor
public class EstadoCuentaService {

    private static final Locale ES = Locale.forLanguageTag("es-PE");

    private final EstudianteUseCase estudianteUseCase;
    private final MatriculaUseCase matriculaUseCase;
    private final MensualidadUseCase mensualidadUseCase;
    private final PadreRepositoryPort padreRepositoryPort;
    private final EventPublisherPort eventPublisherPort;
    private final Clock clock;

    public Optional<EstadoCuentaDTO> estadoDe(Long estudianteId) {
        return estudianteUseCase.getEstudianteById(estudianteId).map(this::armar);
    }

    /** Resumen de todos los estudiantes con matrícula, para la vista del director. */
    public List<EstadoCuentaDTO> resumenGeneral() {
        return estudianteUseCase.getAllEstudiantes().stream()
                .map(this::armar)
                .filter(ec -> !ec.getMovimientos().isEmpty())
                .sorted(Comparator.comparing(EstadoCuentaDTO::getTotalVencido).reversed()
                        .thenComparing(EstadoCuentaDTO::getEstudianteNombre))
                .toList();
    }

    /**
     * Envía un recordatorio a las familias de los estudiantes indicados (o de todos los que tengan
     * cuotas vencidas si la lista viene vacía). Solo se avisa a quienes deben algo.
     */
    public Map<String, Integer> enviarRecordatorios(List<Long> estudianteIds) {
        List<EstadoCuentaDTO> objetivos = (estudianteIds == null || estudianteIds.isEmpty())
                ? resumenGeneral().stream().filter(ec -> ec.getTotalVencido() > 0).toList()
                : estudianteIds.stream().map(this::estadoDe).flatMap(Optional::stream).toList();

        int estudiantes = 0;
        Set<Long> familias = new HashSet<>();
        for (EstadoCuentaDTO ec : objetivos) {
            double deuda = ec.getTotalVencido() + ec.getTotalPendiente();
            if (deuda <= 0) continue;
            List<Long> usuariosPadres = padreRepositoryPort.findByHijoId(ec.getEstudianteId()).stream()
                    .filter(Padre::isActivo)
                    .filter(p -> p.getUsuario() != null)
                    .map(p -> p.getUsuario().getId())
                    .toList();
            if (usuariosPadres.isEmpty()) continue;
            eventPublisherPort.publish(new RecordatorioPensionEvent(
                    ec.getEstudianteId(), deuda, mensajeRecordatorio(ec), usuariosPadres));
            estudiantes++;
            familias.addAll(usuariosPadres);
        }
        return Map.of("estudiantes", estudiantes, "familias", familias.size());
    }

    String mensajeRecordatorio(EstadoCuentaDTO ec) {
        String nombre = ec.getEstudianteNombre();
        if (ec.getTotalVencido() > 0) {
            return String.format(ES, "Recordatorio de pensión: %s tiene %d cuota(s) vencida(s) por S/ %.2f. "
                    + "Puedes ver el detalle en Pagos de la intranet.", nombre, ec.getCuotasVencidas(), ec.getTotalVencido());
        }
        String fecha = ec.getProximoVencimiento() == null ? "" :
                " La próxima vence el " + ec.getProximoVencimiento().getDayOfMonth() + " de "
                        + ec.getProximoVencimiento().getMonth().getDisplayName(TextStyle.FULL, ES) + ".";
        return String.format(ES, "Recordatorio de pensión: %s tiene S/ %.2f por pagar.%s",
                nombre, ec.getTotalPendiente(), fecha);
    }

    EstadoCuentaDTO armar(Estudiante e) {
        LocalDate hoy = LocalDate.now(clock);
        List<Movimiento> movimientos = new ArrayList<>();

        Optional<Matricula> matricula = matriculaUseCase.getAllMatriculas().stream()
                .filter(m -> m.getEstudiante() != null && e.getId().equals(m.getEstudiante().getId()))
                .max(Comparator.comparing(m -> m.getAño() == null ? 0 : m.getAño()));
        matricula.ifPresent(m -> movimientos.add(Movimiento.builder()
                .id(m.getId())
                .tipo("MATRICULA")
                .concepto("Matrícula " + m.getAño())
                .monto(nz(m.getMontoMatricula()))
                .estado(m.getEstadoPago() == Matricula.EstadoPago.PAGADO ? "PAGADO" : "PENDIENTE")
                .build()));

        Integer anio = matricula.map(Matricula::getAño).orElse(null);
        mensualidadUseCase.getByEstudiante(e.getId()).stream()
                .filter(me -> anio == null || anio.equals(me.getAño()))
                .sorted(Comparator.comparing((Mensualidad me) -> me.getAño() == null ? 0 : me.getAño())
                        .thenComparing(me -> me.getMes() == null ? 0 : me.getMes().numero()))
                .forEach(me -> movimientos.add(Movimiento.builder()
                        .id(me.getId())
                        .tipo("PENSION")
                        .concepto("Pensión de " + nombreMes(me.getMes()) + " " + me.getAño())
                        .monto(nz(me.getMonto()))
                        .estado(estadoPension(me, hoy))
                        .fechaVencimiento(me.getFechaVencimiento())
                        .fechaPago(me.getFechaPago())
                        .build()));

        double pagado = suma(movimientos, "PAGADO");
        double pendiente = suma(movimientos, "PENDIENTE");
        double vencido = suma(movimientos, "VENCIDO");
        double revision = suma(movimientos, "EN_REVISION");
        LocalDate proximo = movimientos.stream()
                .filter(mv -> "PENDIENTE".equals(mv.getEstado()) && mv.getFechaVencimiento() != null)
                .map(Movimiento::getFechaVencimiento).min(LocalDate::compareTo).orElse(null);
        int vencidas = (int) movimientos.stream().filter(mv -> "VENCIDO".equals(mv.getEstado())).count();

        String nombre = e.getUsuario() == null ? "Estudiante " + e.getId()
                : (e.getUsuario().getNombre() + " " + Objects.toString(e.getUsuario().getApellido(), "")).trim();
        return EstadoCuentaDTO.builder()
                .estudianteId(e.getId())
                .estudianteNombre(nombre)
                .nivel(e.getNivel() == null ? null : e.getNivel().name())
                .grado(e.getGrado())
                .seccion(e.getSeccion())
                .anio(anio)
                .movimientos(movimientos)
                .totalPagado(pagado)
                .totalPendiente(pendiente)
                .totalVencido(vencido)
                .totalEnRevision(revision)
                .proximoVencimiento(proximo)
                .cuotasVencidas(vencidas)
                .build();
    }

    static String estadoPension(Mensualidad me, LocalDate hoy) {
        if (me.getEstadoPago() == Mensualidad.EstadoPago.PAGADO) return "PAGADO";
        if (me.getEstadoPago() == Mensualidad.EstadoPago.EN_REVISION) return "EN_REVISION";
        if (me.getFechaVencimiento() != null && me.getFechaVencimiento().isBefore(hoy)) return "VENCIDO";
        return "PENDIENTE";
    }

    private static String nombreMes(Mensualidad.Mes mes) {
        if (mes == null) return "";
        String m = mes.name().toLowerCase(ES);
        return m;
    }

    private static double suma(List<Movimiento> ms, String estado) {
        return ms.stream().filter(m -> estado.equals(m.getEstado())).mapToDouble(Movimiento::getMonto).sum();
    }

    private static double nz(Double d) { return d == null ? 0d : d; }
}
