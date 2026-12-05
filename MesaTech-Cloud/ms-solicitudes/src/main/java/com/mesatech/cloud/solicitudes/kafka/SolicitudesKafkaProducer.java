package com.mesatech.cloud.solicitudes.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class SolicitudesKafkaProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final OperationalLogService opLog;
    private final String topicCreadas;
    private final String topicEstado;

    public SolicitudesKafkaProducer(KafkaTemplate<String, String> kafkaTemplate,
                                    ObjectMapper objectMapper,
                                    OperationalLogService opLog,
                                    @Value("${mesatech.kafka.topics.creadas:mesatech.solicitudes.creadas}") String topicCreadas,
                                    @Value("${mesatech.kafka.topics.estado:mesatech.solicitudes.estado}") String topicEstado) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.opLog = opLog;
        this.topicCreadas = topicCreadas;
        this.topicEstado = topicEstado;
    }

    public void publicarSolicitudCreada(SolicitudCreadaEvent event) {
        enviar(topicCreadas, String.valueOf(event.getSolicitudId()), event.getEventId(), event);
    }

    public void publicarEstadoCambiado(SolicitudEstadoCambiadoEvent event) {
        enviar(topicEstado, String.valueOf(event.getSolicitudId()), event.getEventId(), event);
    }

    private void enviar(String topic, String key, String eventId, Object event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, key, payload).whenComplete((result, ex) -> {
                if (ex != null) {
                    opLog.registrar("ERROR", "ms-solicitudes", "producer", topic, null, null, key,
                            eventId, "ENVIO_FALLIDO", ex.getMessage());
                } else {
                    opLog.registrar("INFO", "ms-solicitudes", "producer", topic,
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset(),
                            key, eventId, "ENVIO_CONFIRMADO", null);
                }
            });
        } catch (JsonProcessingException e) {
            opLog.registrar("ERROR", "ms-solicitudes", "producer", topic, null, null, key,
                    eventId, "SERIALIZACION_FALLIDA", e.getMessage());
        }
    }
}
