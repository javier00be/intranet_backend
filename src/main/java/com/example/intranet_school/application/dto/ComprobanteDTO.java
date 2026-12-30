package com.example.intranet_school.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComprobanteDTO {
    private Long id;
    private String tipo;
    private String serie;
    private Integer numero;
    private String numeroCompleto;
    private LocalDate fechaEmision;
    private String origenTipo;
    private Long origenId;
    private Long estudianteId;
    private String estudianteNombre;
    private String clienteTipoDocumento;
    private String clienteNumeroDocumento;
    private String clienteNombre;
    private String clienteDireccion;
    private String clienteEmail;
    private String descripcion;
    private Double total;
    private String afectacionIgv;
    private Double igv;
    private String estado;
    private String proveedor;
    private boolean simulado;
    private String mensajeSunat;
    private String enlacePdf;
    private String enlaceXml;
    private String codigoHash;
    private String motivoAnulacion;
    private LocalDateTime creadoEn;
}
