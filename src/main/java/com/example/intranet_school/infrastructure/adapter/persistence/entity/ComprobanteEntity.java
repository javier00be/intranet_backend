package com.example.intranet_school.infrastructure.adapter.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Boleta o factura electrónica emitida por un pago (matrícula o pensión).
 * Guarda el origen por id y sin clave foránea: un comprobante es un documento tributario
 * y debe seguir existiendo aunque el pago se modifique.
 */
@Entity
@Table(name = "comprobantes",
        uniqueConstraints = @UniqueConstraint(name = "uk_comprobante_serie_numero", columnNames = {"serie", "numero"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComprobanteEntity {

    public enum Tipo { BOLETA, FACTURA }
    public enum Origen { MATRICULA, PENSION }
    /** SIMULADO: demo, no se envió a SUNAT. PENDIENTE: enviado, SUNAT aún no responde. */
    public enum Estado { SIMULADO, ACEPTADO, PENDIENTE, RECHAZADO, ANULADO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Tipo tipo;

    @Column(nullable = false, length = 4)
    private String serie;

    @Column(nullable = false)
    private Integer numero;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;

    @Enumerated(EnumType.STRING)
    @Column(name = "origen_tipo", nullable = false, length = 10)
    private Origen origenTipo;

    @Column(name = "origen_id", nullable = false)
    private Long origenId;

    @Column(name = "estudiante_id")
    private Long estudianteId;

    @Column(name = "estudiante_nombre")
    private String estudianteNombre;

    /** Código SUNAT del documento del cliente: 1 DNI, 6 RUC, 4 carné de extranjería, - sin documento. */
    @Column(name = "cliente_tipo_documento", nullable = false, length = 2)
    private String clienteTipoDocumento;

    @Column(name = "cliente_numero_documento", length = 15)
    private String clienteNumeroDocumento;

    @Column(name = "cliente_nombre", nullable = false)
    private String clienteNombre;

    @Column(name = "cliente_direccion")
    private String clienteDireccion;

    @Column(name = "cliente_email")
    private String clienteEmail;

    @Column(nullable = false)
    private String descripcion;

    @Column(nullable = false)
    private Double total;

    /** Afectación del IGV usada: EXONERADO, INAFECTO o GRAVADO. */
    @Column(name = "afectacion_igv", nullable = false, length = 10)
    private String afectacionIgv;

    @Column(nullable = false)
    private Double igv;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Estado estado;

    /** Quién emitió: SIMULADO o NUBEFACT. */
    @Column(nullable = false, length = 12)
    private String proveedor;

    @Column(name = "mensaje_sunat", columnDefinition = "TEXT")
    private String mensajeSunat;

    @Column(name = "enlace_pdf", length = 500)
    private String enlacePdf;

    @Column(name = "enlace_xml", length = 500)
    private String enlaceXml;

    @Column(name = "codigo_hash", length = 100)
    private String codigoHash;

    @Column(name = "motivo_anulacion")
    private String motivoAnulacion;

    @Column(name = "creado_por")
    private String creadoPor;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn;

    public String getNumeroCompleto() {
        return serie + "-" + String.format("%08d", numero);
    }

    /** Un comprobante anulado o rechazado deja libre el pago para emitir otro. */
    public boolean bloqueaElPago() {
        return estado != Estado.ANULADO && estado != Estado.RECHAZADO;
    }
}
