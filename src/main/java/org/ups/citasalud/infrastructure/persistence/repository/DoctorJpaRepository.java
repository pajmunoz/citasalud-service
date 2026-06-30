package org.ups.citasalud.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ups.citasalud.infrastructure.persistence.entity.DoctorEntity;

import java.util.List;
import java.util.UUID;

public interface DoctorJpaRepository extends JpaRepository<DoctorEntity, UUID> {

    List<DoctorEntity> findByActiveTrue();
}
