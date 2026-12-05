package com.mesatech.cloud.solicitudes.repository;

import com.mesatech.cloud.solicitudes.entity.RechazoKafkaSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RechazoKafkaSolicitudRepository extends JpaRepository<RechazoKafkaSolicitud, Long> {
    List<RechazoKafkaSolicitud> findAllByOrderByIdDesc();
}
