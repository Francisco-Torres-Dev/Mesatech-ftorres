package com.mesatech.cloud.catalogo.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mesatech.cloud.catalogo.entity.RechazoKafkaCatalogo;
import com.mesatech.cloud.catalogo.repository.RechazoKafkaCatalogoRepository;
import com.mesatech.cloud.catalogo.service.AuditoriaPrioridadKafkaService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CatalogoKafkaConsumer {

    private final ObjectMapper objectMapper;
    private final Validator validator;
    private final AuditoriaPrioridadKafkaService auditoriaService;
    private final RechazoKafkaCatalogoRepository rechazoRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final OperationalLogService opLog;
    private final String dlqTopic;

    public CatalogoKafkaConsumer(ObjectMapper objectMapper,
                                 Validator validator,
                                 AuditoriaPrioridadKafkaService auditoriaService,
                                 RechazoKafkaCatalogoRepository rechazoRepository,
                                 KafkaTemplate<String, String> kafkaTemplate,
                                 OperationalLogService opLog,
                                 @Value("${mesatech.kafka.topics.dlq:mesatech.eventos.dlq}") String dlqTopic) {
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.auditoriaService = auditoriaService;
        this.rechazoRepository = rechazoRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.opLog = opLog;
        this.dlqTopic = dlqTopic;
    }

    @KafkaListener(
            topics = "${mesatech.kafka.topics.prioridades:mesatech.catalogo.prioridades}",
            groupId = "${mesatech.kafka.groups.prioridades:ms-catalogo-auditoria-group}",
            concurrency = "${mesatech.kafka.concurrency:3}"
    )
    public void consumirCambioPrioridad(ConsumerRecord<String, String> record) {
        String topic = record.topic();
        int partition = record.partition();
        long offset = record.offset();
        String key = record.key();
        String payload = record.value();
        String groupId = "ms-catalogo-auditoria-group";

        PrioridadNombreCambiadaEvent event;
        try {
            event = objectMapper.readValue(payload, PrioridadNombreCambiadaEvent.class);
        } catch (Exception ex) {
            String eventId = extraerEventId(payload);
            registrarRechazo(groupId, topic, partition, offset, key, eventId, "json",
                    "Payload JSON inválido o tipo incompatible: " + ex.getMessage(), payload);
            return;
        }

        Set<ConstraintViolation<PrioridadNombreCambiadaEvent>> violations = validator.validate(event);
        if (!violations.isEmpty()) {
            String campos = violations.stream()
                    .map(v -> v.getPropertyPath().toString())
                    .distinct()
                    .collect(Collectors.joining(", "));
            String motivos = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining(" | "));
            registrarRechazo(groupId, topic, partition, offset, key, event.getEventId(), campos, motivos, payload);
            return;
        }

        auditoriaService.procesarCambioPrioridad(event, topic, partition, offset, key, groupId);
    }

    private void registrarRechazo(String groupId, String topic, int partition, long offset,
                                  String key, String eventId, String campo, String motivo, String rawPayload) {
        RechazoKafkaCatalogo rechazo = new RechazoKafkaCatalogo();
        rechazo.setEventId(eventId);
        rechazo.setTopico(topic);
        rechazo.setParticion(partition);
        rechazo.setOffsetMsg(offset);
        rechazo.setRecordKey(key);
        rechazo.setCampo(campo.length() > 100 ? campo.substring(0, 100) : campo);
        rechazo.setMotivo(motivo.length() > 500 ? motivo.substring(0, 500) : motivo);
        rechazo.setRechazadoEn(Instant.now());
        rechazoRepository.save(rechazo);

        opLog.registrar("WARN", "ms-catalogo", groupId, topic, partition, offset, key, eventId,
                "RECHAZADO_DTO", "campo=" + campo + ", motivo=" + motivo);
        kafkaTemplate.send(dlqTopic, key, rawPayload);
    }

    private String extraerEventId(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            return node.hasNonNull("eventId") ? node.get("eventId").asText() : null;
        } catch (Exception e) {
            return null;
        }
    }
}
