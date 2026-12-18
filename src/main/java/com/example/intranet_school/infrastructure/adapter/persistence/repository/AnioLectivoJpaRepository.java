package com.example.intranet_school.infrastructure.adapter.persistence.repository;

import com.example.intranet_school.domain.model.AnioLectivo;
import com.example.intranet_school.infrastructure.adapter.persistence.entity.AnioLectivoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AnioLectivoJpaRepository extends JpaRepository<AnioLectivoEntity, Long> {
    Optional<AnioLectivoEntity> findByEstado(AnioLectivo.Estado estado);
}
