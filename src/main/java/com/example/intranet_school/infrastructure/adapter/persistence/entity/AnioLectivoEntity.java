package com.example.intranet_school.infrastructure.adapter.persistence.entity;

import com.example.intranet_school.domain.model.AnioLectivo;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "anios_lectivos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnioLectivoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Integer anio;

    @Column(name = "fecha_inicio")
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnioLectivo.Estado estado;

    private String descripcion;
}
