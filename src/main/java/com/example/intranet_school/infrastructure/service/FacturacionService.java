package com.example.intranet_school.infrastructure.service;

import com.example.intranet_school.application.dto.ComprobanteDTO;
import com.example.intranet_school.application.dto.EmitirComprobanteRequest;
import com.example.intranet_school.application.dto.PagoPorFacturarDTO;
import com.example.intranet_school.domain.model.Estudiante;
import com.example.intranet_school.domain.model.Matricula;
import com.example.intranet_school.domain.model.Mensualidad;
import com.example.intranet_school.domain.model.Padre;
import com.example.intranet_school.domain.model.Usuario;
import com.example.intranet_school.domain.ports.in.EstudianteUseCase;
import com.example.intranet_school.domain.ports.in.MatriculaUseCase;
import com.example.intranet_school.domain.ports.out.MensualidadRepositoryPort;
import com.example.intranet_school.domain.ports.out.PadreRepositoryPort;
import com.example.intranet_school.infrastructure.adapter.persistence.entity.ComprobanteEntity;
import com.example.intranet_school.infrastructure.adapter.persistence.entity.ComprobanteEntity.Estado;
import com.example.intranet_school.infrastructure.adapter.persistence.entity.ComprobanteEntity.Origen;
import com.example.intranet_school.infrastructure.adapter.persistence.repository.ComprobanteJpaRepository;
import com.example.intranet_school.infrastructure.facturacion.AfectacionIgv;
import com.example.intranet_school.infrastructure.facturacion.ProveedorFacturacion;
import com.example.intranet_school.infrastructure.facturacion.ResultadoEmision;
import com.example.intranet_school.infrastructure.facturacion.SolicitudComprobante;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Boletas y facturas electrónicas por los pagos del colegio (matrículas y pensiones).
 * La emisión la hace un servicio externo; en la demo, o sin configurarlo, es simulada.
 */
@Service
public class FacturacionService {

    /** SUNAT pide identificar al cliente en boletas de S/ 700 o más. */
    static final double TOPE_BOLETA_SIN_DOCUMENTO = 700.0;
    /** Plazo de SUNAT para anular (comunicación de baja o resumen diario). */
    static final int DIAS_PARA_ANULAR = 7;

    private static final Locale ES = Locale.forLanguageTag("es-PE");

    private final ComprobanteJpaRepository comprobantes;
    private final MatriculaUseCase matriculaUseCase;
    private final MensualidadRepositoryPort mensualidades;
    private final EstudianteUseCase estudianteUseCase;
    private final PadreRepositoryPort padres;
    private final ProveedorFacturacion proveedor;
    private final Clock clock;
    private final String serieBoleta;
    private final String serieFactura;
    private final AfectacionIgv afectacion;

    public FacturacionService(ComprobanteJpaRepository comprobantes,
                              MatriculaUseCase matriculaUseCase,
                              MensualidadRepositoryPort mensualidades,
                              EstudianteUseCase estudianteUseCase,
                              PadreRepositoryPort padres,
                              ProveedorFacturacion proveedor,
                              Clock clock,
                              @Value("${app.facturacion.serie-boleta:B001}") String serieBoleta,
                              @Value("${app.facturacion.serie-factura:F001}") String serieFactura,
                              @Value("${app.facturacion.afectacion-igv:EXONERADO}") String afectacion) {
        this.comprobantes = comprobantes;
        this.matriculaUseCase = matriculaUseCase;
        this.mensualidades = mensualidades;
        this.estudianteUseCase = estudianteUseCase;
        this.padres = padres;
        this.proveedor = proveedor;
        this.clock = clock;
        this.serieBoleta = serieBoleta.trim().toUpperCase(ES);
        this.serieFactura = serieFactura.trim().toUpperCase(ES);
        this.afectacion = AfectacionIgv.desde(afectacion);
    }

    public Map<String, Object> info() {
        return Map.of(
                "proveedor", proveedor.nombre(),
                "simulado", "SIMULADO".equals(proveedor.nombre()),
                "serieBoleta", serieBoleta,
                "serieFactura", serieFactura,
                "afectacionIgv", afectacion.name());
    }

    public List<ComprobanteDTO> listar() {
        return comprobantes.findAllByOrderByCreadoEnDesc().stream().map(this::toDto).toList();
    }

    public List<ComprobanteDTO> deEstudiante(Long estudianteId) {
        return comprobantes.findByEstudianteIdOrderByCreadoEnDesc(estudianteId).stream().map(this::toDto).toList();
    }

    /** Matrículas y pensiones cobradas que aún no tienen un comprobante vigente. */
    public List<PagoPorFacturarDTO> porFacturar() {
        Set<String> facturados = comprobantes.findAll().stream()
                .filter(ComprobanteEntity::bloqueaElPago)
                .map(c -> c.getOrigenTipo() + ":" + c.getOrigenId())
                .collect(Collectors.toSet());

        Stream<Pago> matriculas = matriculaUseCase.getAllMatriculas().stream()
                .filter(m -> m.getEstadoPago() == Matricula.EstadoPago.PAGADO)
                .map(this::pagoDe);
        Stream<Pago> pensiones = mensualidades.findAll().stream()
                .filter(me -> me.getEstadoPago() == Mensualidad.EstadoPago.PAGADO)
                .map(this::pagoDe);

        return Stream.concat(matriculas, pensiones)
                .filter(p -> !facturados.contains(p.origen() + ":" + p.id()))
                .sorted(Comparator.comparing((Pago p) -> p.fechaPago() == null ? LocalDateTime.MIN : p.fechaPago()).reversed())
                .map(p -> {
                    Optional<Padre> padre = padreDe(p.estudianteId());
                    return PagoPorFacturarDTO.builder()
                            .origenTipo(p.origen().name())
                            .origenId(p.id())
                            .estudianteId(p.estudianteId())
                            .estudianteNombre(p.estudianteNombre())
                            .concepto(p.concepto())
                            .monto(p.monto())
                            .fechaPago(p.fechaPago())
                            .sugeridoTipoDocumento(padre.map(pa -> vacio(pa.getDni()) ? null : "1").orElse(null))
                            .sugeridoNumeroDocumento(padre.map(Padre::getDni).orElse(null))
                            .sugeridoNombre(padre.map(pa -> nombreCompleto(pa.getUsuario())).orElse(null))
                            .sugeridoEmail(padre.map(pa -> pa.getUsuario() == null ? null : pa.getUsuario().getEmail()).orElse(null))
                            .build();
                })
                .toList();
    }

    public synchronized ComprobanteDTO emitir(EmitirComprobanteRequest req, String usuario) {
        boolean factura = "FACTURA".equalsIgnoreCase(texto(req.getTipo()));
        if (!factura && !"BOLETA".equalsIgnoreCase(texto(req.getTipo()))) {
            throw new IllegalArgumentException("Elige si es boleta o factura.");
        }
        Origen origen;
        try {
            origen = Origen.valueOf(texto(req.getOrigenTipo()).toUpperCase(ES));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Indica si el pago es una matrícula o una pensión.");
        }
        if (req.getOrigenId() == null) throw new IllegalArgumentException("Falta el pago a facturar.");

        Pago pago = buscarPago(origen, req.getOrigenId());
        boolean yaTiene = comprobantes.findByOrigenTipoAndOrigenId(origen, pago.id()).stream()
                .anyMatch(ComprobanteEntity::bloqueaElPago);
        if (yaTiene) throw new IllegalStateException("Este pago ya tiene un comprobante emitido.");

        Cliente cliente = validarCliente(factura, req, pago.monto());
        String serie = factura ? serieFactura : serieBoleta;
        int numero = comprobantes.ultimoNumero(serie) + 1;
        LocalDate hoy = LocalDate.now(clock);

        SolicitudComprobante solicitud = new SolicitudComprobante(factura, serie, numero, hoy,
                cliente.tipo(), cliente.numero(), cliente.nombre(), cliente.direccion(),
                pago.concepto(), pago.monto(), afectacion);
        ResultadoEmision r = proveedor.emitir(solicitud);

        ComprobanteEntity c = ComprobanteEntity.builder()
                .tipo(factura ? ComprobanteEntity.Tipo.FACTURA : ComprobanteEntity.Tipo.BOLETA)
                .serie(serie)
                .numero(numero)
                .fechaEmision(hoy)
                .origenTipo(origen)
                .origenId(pago.id())
                .estudianteId(pago.estudianteId())
                .estudianteNombre(pago.estudianteNombre())
                .clienteTipoDocumento(cliente.tipo())
                .clienteNumeroDocumento(cliente.numero())
                .clienteNombre(cliente.nombre())
                .clienteDireccion(cliente.direccion())
                .clienteEmail(vacio(req.getClienteEmail()) ? null : req.getClienteEmail().trim())
                .descripcion(pago.concepto())
                .total(AfectacionIgv.redondear(pago.monto()))
                .afectacionIgv(afectacion.name())
                .igv(afectacion.igvDe(pago.monto()))
                .estado(estadoDe(r))
                .proveedor(proveedor.nombre())
                .mensajeSunat(r.mensaje())
                .enlacePdf(r.enlacePdf())
                .enlaceXml(r.enlaceXml())
                .codigoHash(r.codigoHash())
                .creadoPor(usuario)
                .creadoEn(LocalDateTime.now(clock))
                .build();
        return toDto(comprobantes.save(c));
    }

    /** Pregunta de nuevo al servicio cómo va un comprobante que SUNAT aún no respondía. */
    public ComprobanteDTO actualizarEstado(Long id) {
        ComprobanteEntity c = buscar(id);
        if (c.getEstado() != Estado.PENDIENTE) return toDto(c);
        ResultadoEmision r = proveedor.consultar(c.getTipo() == ComprobanteEntity.Tipo.FACTURA, c.getSerie(), c.getNumero());
        c.setEstado(estadoDe(r));
        c.setMensajeSunat(r.mensaje());
        if (r.enlacePdf() != null) c.setEnlacePdf(r.enlacePdf());
        if (r.enlaceXml() != null) c.setEnlaceXml(r.enlaceXml());
        if (r.codigoHash() != null) c.setCodigoHash(r.codigoHash());
        return toDto(comprobantes.save(c));
    }

    public ComprobanteDTO anular(Long id, String motivo) {
        ComprobanteEntity c = buscar(id);
        if (c.getEstado() == Estado.ANULADO) throw new IllegalStateException("Este comprobante ya está anulado.");
        if (c.getEstado() == Estado.RECHAZADO) {
            throw new IllegalStateException("SUNAT rechazó este comprobante, así que no hace falta anularlo.");
        }
        if (vacio(motivo)) throw new IllegalArgumentException("Escribe el motivo de la anulación.");
        long dias = ChronoUnit.DAYS.between(c.getFechaEmision(), LocalDate.now(clock));
        if (dias > DIAS_PARA_ANULAR) {
            throw new IllegalStateException("Pasaron más de " + DIAS_PARA_ANULAR + " días desde la emisión. "
                    + "Para revertirlo hay que emitir una nota de crédito, que aún no está en la intranet.");
        }
        ResultadoEmision r = proveedor.anular(c.getTipo() == ComprobanteEntity.Tipo.FACTURA,
                c.getSerie(), c.getNumero(), motivo.trim());
        if (Boolean.FALSE.equals(r.aceptado())) {
            throw new IllegalStateException("SUNAT no aceptó la anulación: " + r.mensaje());
        }
        c.setEstado(Estado.ANULADO);
        c.setMotivoAnulacion(motivo.trim());
        c.setMensajeSunat(r.aceptado() == null
                ? "Anulación enviada; SUNAT aún no confirma." : r.mensaje());
        return toDto(comprobantes.save(c));
    }

    public Optional<ComprobanteDTO> porId(Long id) {
        return comprobantes.findById(id).map(this::toDto);
    }

    // ─── Internos ─────────────────────────────────────────────────────────

    record Pago(Origen origen, Long id, Long estudianteId, String estudianteNombre,
                String concepto, double monto, LocalDateTime fechaPago) { }

    record Cliente(String tipo, String numero, String nombre, String direccion) { }

    private Pago buscarPago(Origen origen, Long id) {
        if (origen == Origen.MATRICULA) {
            Matricula m = matriculaUseCase.getMatriculaById(id)
                    .orElseThrow(() -> new IllegalArgumentException("No encontramos esa matrícula."));
            if (m.getEstadoPago() != Matricula.EstadoPago.PAGADO) {
                throw new IllegalStateException("Solo se emite comprobante de pagos ya cobrados.");
            }
            return pagoDe(m);
        }
        Mensualidad me = mensualidades.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No encontramos esa pensión."));
        if (me.getEstadoPago() != Mensualidad.EstadoPago.PAGADO) {
            throw new IllegalStateException("Solo se emite comprobante de pagos ya cobrados.");
        }
        return pagoDe(me);
    }

    private Pago pagoDe(Matricula m) {
        Estudiante e = m.getEstudiante();
        String nombre = nombreEstudiante(e);
        return new Pago(Origen.MATRICULA, m.getId(), e == null ? null : e.getId(), nombre,
                "Matrícula " + m.getAño() + " - " + nombre, valor(m.getMontoMatricula()), m.getFechaCreacion());
    }

    private Pago pagoDe(Mensualidad me) {
        Estudiante e = me.getMatricula() == null ? null : me.getMatricula().getEstudiante();
        String nombre = nombreEstudiante(e);
        String mes = me.getMes() == null ? "" : me.getMes().name().charAt(0) + me.getMes().name().substring(1).toLowerCase(ES);
        return new Pago(Origen.PENSION, me.getId(), e == null ? null : e.getId(), nombre,
                "Pensión de " + mes + " " + me.getAño() + " - " + nombre, valor(me.getMonto()), me.getFechaPago());
    }

    Cliente validarCliente(boolean factura, EmitirComprobanteRequest req, double monto) {
        String tipo = texto(req.getClienteTipoDocumento());
        String numero = texto(req.getClienteNumeroDocumento()).replaceAll("\\s", "");
        String nombre = texto(req.getClienteNombre());
        String direccion = vacio(req.getClienteDireccion()) ? null : req.getClienteDireccion().trim();

        if (factura) {
            if (!"6".equals(tipo) || !numero.matches("(10|15|17|20)\\d{9}")) {
                throw new IllegalArgumentException("La factura necesita un RUC válido de 11 dígitos.");
            }
            if (nombre.isEmpty()) throw new IllegalArgumentException("Escribe la razón social.");
            if (direccion == null) throw new IllegalArgumentException("La factura necesita la dirección fiscal.");
            return new Cliente("6", numero, nombre.toUpperCase(ES), direccion);
        }
        switch (tipo) {
            case "1" -> {
                if (!numero.matches("\\d{8}")) throw new IllegalArgumentException("El DNI debe tener 8 dígitos.");
            }
            case "4" -> {
                if (!numero.matches("[A-Za-z0-9]{6,12}")) {
                    throw new IllegalArgumentException("El carné de extranjería no es válido.");
                }
            }
            case "6" -> {
                if (!numero.matches("(10|15|17|20)\\d{9}")) throw new IllegalArgumentException("El RUC debe tener 11 dígitos.");
            }
            case "-" -> {
                if (monto >= TOPE_BOLETA_SIN_DOCUMENTO) {
                    throw new IllegalArgumentException("Para boletas de S/ 700 o más, SUNAT pide el documento del cliente.");
                }
                return new Cliente("-", null, nombre.isEmpty() ? "CLIENTE VARIOS" : nombre.toUpperCase(ES), direccion);
            }
            default -> throw new IllegalArgumentException("Elige el tipo de documento del cliente.");
        }
        if (nombre.isEmpty()) throw new IllegalArgumentException("Escribe el nombre del cliente.");
        return new Cliente(tipo, numero.toUpperCase(ES), nombre.toUpperCase(ES), direccion);
    }

    static Estado estadoDe(ResultadoEmision r) {
        if (r.simulado()) return Estado.SIMULADO;
        if (r.aceptado() == null) return Estado.PENDIENTE;
        return r.aceptado() ? Estado.ACEPTADO : Estado.RECHAZADO;
    }

    private ComprobanteEntity buscar(Long id) {
        return comprobantes.findById(id).orElseThrow(() -> new IllegalArgumentException("No encontramos ese comprobante."));
    }

    private Optional<Padre> padreDe(Long estudianteId) {
        if (estudianteId == null) return Optional.empty();
        return padres.findByHijoId(estudianteId).stream().filter(Padre::isActivo).findFirst();
    }

    private String nombreEstudiante(Estudiante e) {
        if (e == null) return "Estudiante";
        Usuario u = e.getUsuario();
        if (u == null && e.getId() != null) {
            u = estudianteUseCase.getEstudianteById(e.getId()).map(Estudiante::getUsuario).orElse(null);
        }
        return u == null ? "Estudiante " + e.getId() : (u.getNombre() + " " + Objects.toString(u.getApellido(), "")).trim();
    }

    private static String nombreCompleto(Usuario u) {
        if (u == null) return null;
        return Stream.of(u.getNombre(), u.getApellido(), u.getApellidoMaterno())
                .filter(s -> s != null && !s.isBlank()).collect(Collectors.joining(" "));
    }

    private ComprobanteDTO toDto(ComprobanteEntity c) {
        return ComprobanteDTO.builder()
                .id(c.getId())
                .tipo(c.getTipo().name())
                .serie(c.getSerie())
                .numero(c.getNumero())
                .numeroCompleto(c.getNumeroCompleto())
                .fechaEmision(c.getFechaEmision())
                .origenTipo(c.getOrigenTipo().name())
                .origenId(c.getOrigenId())
                .estudianteId(c.getEstudianteId())
                .estudianteNombre(c.getEstudianteNombre())
                .clienteTipoDocumento(c.getClienteTipoDocumento())
                .clienteNumeroDocumento(c.getClienteNumeroDocumento())
                .clienteNombre(c.getClienteNombre())
                .clienteDireccion(c.getClienteDireccion())
                .clienteEmail(c.getClienteEmail())
                .descripcion(c.getDescripcion())
                .total(c.getTotal())
                .afectacionIgv(c.getAfectacionIgv())
                .igv(c.getIgv())
                .estado(c.getEstado().name())
                .proveedor(c.getProveedor())
                .simulado("SIMULADO".equals(c.getProveedor()))
                .mensajeSunat(c.getMensajeSunat())
                .enlacePdf(c.getEnlacePdf())
                .enlaceXml(c.getEnlaceXml())
                .codigoHash(c.getCodigoHash())
                .motivoAnulacion(c.getMotivoAnulacion())
                .creadoEn(c.getCreadoEn())
                .build();
    }

    private static double valor(Double d) {
        return d == null ? 0.0 : d;
    }

    private static boolean vacio(String s) {
        return s == null || s.isBlank();
    }

    private static String texto(String s) {
        return s == null ? "" : s.trim();
    }
}
