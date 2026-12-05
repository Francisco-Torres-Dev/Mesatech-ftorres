package com.mesatech.cloud.solicitudes.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mesatech.cloud.solicitudes.entity.RechazoKafkaSolicitud;
import com.mesatech.cloud.solicitudes.repository.RechazoKafkaSolicitudRepository;
import com.mesatech.cloud.solicitudes.service.SeguimientoKafkaService;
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
public class SolicitudesKafkaConsumer {

    private final ObjectMapper objectMapper;
    private final Validator validator;
    private final SeguimientoKafkaService seguimientoService;
    private final RechazoKafkaSolicitudRepository rechazoRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final OperationalLogService opLog;
    private final String dlqTopic;

    public SolicitudesKafkaConsumer(ObjectMapper objectMapper,
                                    Validator validator,
                                    SeguimientoKafkaService seguimientoService,
                                    RechazoKafkaSolicitudRepository rechazoRepository,
                                    KafkaTemplate<String, String> kafkaTemplate,
                                    OperationalLogService opLog,
                                    @Value("${mesatech.kafka.topics.dlq:mesatech.eventos.dlq}") String dlqTopic) {
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.seguimientoService = seguimientoService;
        this.rechazoRepository = rechazoRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.opLog = opLog;
        this.dlqTopic = dlqTopic;
    }

    @KafkaListener(
            topics = "${mesatech.kafka.topics.creadas:mesatech.solicitudes.creadas}",
            groupId = "${mesatech.kafka.groups.creadas:ms-solicitudes-seguimiento-group}",
            concurrency = "${mesatech.kafka.concurrency:3}"
    )
    public void consumirSolicitudCreada(ConsumerRecord<String, String> record) {
        String topic = record.topic();
        int partition = record.partition();
        long offset = record.offset();
        String key = record.key();
        String payload = record.value();
        String groupId = "ms-solicitudes-seguimiento-group";

        SolicitudCreadaEvent event;
        try {
            event = objectMapper.readValue(payload, SolicitudCreadaEvent.class);
        } catch (Exception ex) {
            registrarRechazo(groupId, topic, partition, offset, key, extraerEventId(payload),
                    "json", "Payload JSON inválido o tipo incompatible: " + ex.getMessage(), payload);
            return;
        }

        Set<ConstraintViolation<SolicitudCreadaEvent>> violations = validator.validate(event);
        if (!violations.isEmpty()) {
            String campos = violations.stream().map(v -> v.getPropertyPath().toString()).distinct().collect(Collectors.joining(", "));
            String motivos = violations.stream().map(v -> v.getPropertyPath() + ": " + v.getMessage()).collect(Collectors.joining(" | "));
            registrarRechazo(groupId, topic, partition, offset, key, event.getEventId(), campos, motivos, payload);
            return;
        }

        seguimientoService.procesarSolicitudCreada(event, topic, partition, offset, key, groupId);
    }

    @KafkaListener(
            topics = "${mesatech.kafka.topics.estado:mesatech.solicitudes.estado}",
            groupId = "${mesatech.kafka.groups.estado:ms-solicitudes-historial-group}",
            concurrency = "${mesatech.kafka.concurrency:3}"
    )
    public void consumirCambioEstado(ConsumerRecord<String, String> record) {
        String topic = record.topic();
        int partition = record.partition();
        long offset = record.offset();
        String key = record.key();
        String payload = record.value();
        String groupId = "ms-solicitudes-historial-group";

        SolicitudEstadoCambiadoEvent event;
        try {
            event = objectMapper.readValue(payload, SolicitudEstadoCambiadoEvent.class);
        } catch (Exception ex) {
            registrarRechazo(groupId, topic, partition, offset, key, extraerEventId(payload),
                    "json", "Payload JSON inválido o tipo incompatible: " + ex.getMessage(), payload);
            return;
        }

        Set<ConstraintViolation<SolicitudEstadoCambiadoEvent>> violations = validator.validate(event);
        if (!violations.isEmpty()) {
            String campos = violations.stream().map(v -> v.getPropertyPath().toString()).distinct().collect(Collectors.joining(", "));
            String motivos = violations.stream().map(v -> v.getPropertyPath() + ": " + v.getMessage()).collect(Collectors.joining(" | "));
            registrarRechazo(groupId, topic, partition, offset, key, event.getEventId(), campos, motivos, payload);
            return;
        }

        seguimientoService.procesarCambioEstado(event, topic, partition, offset, key, groupId);
    }

    private void registrarRechazo(String groupId, String topic, int partition, long offset,
                                  String key, String eventId, String campo, String motivo, String rawPayload) {
        RechazoKafkaSolicitud rechazo = new RechazoKafkaSolicitud();
        rechazo.setEventId(eventId);
        rechazo.setTopico(topic);
        rechazo.setParticion(partition);
        rechazo.setOffsetMsg(offset);
        rechazo.setRecordKey(key);
        rechazo.setCampo(campo.length() > 100 ? campo.substring(0, 100) : campo);
        rechazo.setMotivo(motivo.length() > 500 ? motivo.substring(0, 500) : motivo);
        rechazo.setRechazadoEn(Instant.now());
        rechazoRepository.save(rechazo);

        opLog.registrar("WARN", "ms-solicitudes", groupId, topic, partition, offset, key, eventId,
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
