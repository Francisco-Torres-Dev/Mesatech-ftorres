package com.mesatech.cloud.catalogo.service;

import com.mesatech.cloud.catalogo.entity.AuditoriaPrioridadKafka;
import com.mesatech.cloud.catalogo.kafka.OperationalLogService;
import com.mesatech.cloud.catalogo.kafka.PrioridadNombreCambiadaEvent;
import com.mesatech.cloud.catalogo.repository.AuditoriaPrioridadKafkaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class AuditoriaPrioridadKafkaService {

    private final AuditoriaPrioridadKafkaRepository repository;
    private final OperationalLogService opLog;

    public AuditoriaPrioridadKafkaService(AuditoriaPrioridadKafkaRepository repository,
                                          OperationalLogService opLog) {
        this.repository = repository;
        this.opLog = opLog;
    }

    @Transactional
    public AuditoriaPrioridadKafka procesarCambioPrioridad(PrioridadNombreCambiadaEvent event,
                                                           String topic,
                                                           int partition,
                                                           long offset,
                                                           String key,
                                                           String groupId) {
        return repository.findByEventId(event.getEventId()).orElseGet(() -> {
            String normAnterior = normalizar(event.getNombreAnterior());
            String normNuevo = normalizar(event.getNombreNuevo());
            boolean soloFormato = normAnterior.equalsIgnoreCase(normNuevo);
            String clasificacion = soloFormato ? "CORRECCION_FORMATO" : "REQUIERE_REVISION";

            AuditoriaPrioridadKafka audit = new AuditoriaPrioridadKafka();
            audit.setEventId(event.getEventId());
            audit.setPrioridadId(event.getPrioridadId());
            audit.setNombreAnterior(event.getNombreAnterior());
            audit.setNombreNuevo(event.getNombreNuevo());
            audit.setClasificacion(clasificacion);
            audit.setRequiereRevision(!soloFormato);
            audit.setTopico(topic);
            audit.setParticion(partition);
            audit.setOffsetMsg(offset);
            audit.setProcesadoEn(Instant.now());

            AuditoriaPrioridadKafka saved = repository.save(audit);
            opLog.registrar("INFO", "ms-catalogo", groupId, topic, partition, offset, key,
                    event.getEventId(), "PROCESADO_OK",
                    "clasificacion=" + clasificacion + ", prioridadId=" + event.getPrioridadId());
            return saved;
        });
    }

    public List<AuditoriaPrioridadKafka> listarAuditorias() {
        return repository.findAllByOrderByIdDesc();
    }

    private String normalizar(String valor) {
        if (valor == null) return "";
        return valor.trim().replaceAll("\\s+", " ");
    }
}
