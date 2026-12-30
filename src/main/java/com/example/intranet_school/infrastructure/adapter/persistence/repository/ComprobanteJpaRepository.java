package com.example.intranet_school.infrastructure.adapter.persistence.repository;

import com.example.intranet_school.infrastructure.adapter.persistence.entity.ComprobanteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ComprobanteJpaRepository extends JpaRepository<ComprobanteEntity, Long> {

    List<ComprobanteEntity> findAllByOrderByCreadoEnDesc();

    List<ComprobanteEntity> findByEstudianteIdOrderByCreadoEnDesc(Long estudianteId);

    List<ComprobanteEntity> findByOrigenTipoAndOrigenId(ComprobanteEntity.Origen origenTipo, Long origenId);

    @Query("select coalesce(max(c.numero), 0) from ComprobanteEntity c where c.serie = :serie")
    int ultimoNumero(String serie);
}
