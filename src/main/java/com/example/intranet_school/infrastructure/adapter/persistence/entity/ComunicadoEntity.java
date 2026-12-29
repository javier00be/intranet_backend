package com.example.intranet_school.infrastructure.adapter.persistence.entity;

import com.example.intranet_school.domain.model.Comunicado;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "comunicados")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComunicadoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Comunicado.Tipo tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Comunicado.Audiencia audiencia;

    @Column(name = "autor_id")
    private Long autorId;

    @Column(name = "autor_nombre")
    private String autorNombre;

    @Column(name = "fecha_publicacion", nullable = false)
    private LocalDateTime fechaPublicacion;

    @Builder.Default
    private boolean activo = true;

    @Enumerated(EnumType.STRING)
    private com.example.intranet_school.domain.model.Estudiante.NivelEducativo nivel;

    private Integer grado;

    @Column(length = 5)
    private String seccion;
}
