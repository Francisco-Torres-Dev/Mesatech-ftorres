package com.mesatech.cloud.solicitudes.repository;

import com.mesatech.cloud.solicitudes.entity.HistorialEstadoKafka;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HistorialEstadoKafkaRepository extends JpaRepository<HistorialEstadoKafka, Long> {
    Optional<HistorialEstadoKafka> findByEventId(String eventId);
    List<HistorialEstadoKafka> findAllByOrderByIdDesc();
}
