package com.mesatech.cloud.catalogo.repository;

import com.mesatech.cloud.catalogo.entity.AuditoriaPrioridadKafka;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AuditoriaPrioridadKafkaRepository extends JpaRepository<AuditoriaPrioridadKafka, Long> {
    Optional<AuditoriaPrioridadKafka> findByEventId(String eventId);
    List<AuditoriaPrioridadKafka> findAllByOrderByIdDesc();
}
