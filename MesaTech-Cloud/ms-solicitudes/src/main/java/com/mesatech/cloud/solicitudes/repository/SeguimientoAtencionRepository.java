package com.mesatech.cloud.solicitudes.repository;

import com.mesatech.cloud.solicitudes.entity.SeguimientoAtencion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeguimientoAtencionRepository extends JpaRepository<SeguimientoAtencion, Long> {
    Optional<SeguimientoAtencion> findByEventId(String eventId);
    List<SeguimientoAtencion> findAllByOrderByIdDesc();
}
