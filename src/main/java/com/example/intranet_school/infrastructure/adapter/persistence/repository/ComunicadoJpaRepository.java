package com.example.intranet_school.infrastructure.adapter.persistence.repository;

import com.example.intranet_school.domain.model.Comunicado;
import com.example.intranet_school.infrastructure.adapter.persistence.entity.ComunicadoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComunicadoJpaRepository extends JpaRepository<ComunicadoEntity, Long> {
    List<ComunicadoEntity> findByAudienciaInOrderByFechaPublicacionDesc(List<Comunicado.Audiencia> audiencias);
    List<ComunicadoEntity> findAllByOrderByFechaPublicacionDesc();
}
