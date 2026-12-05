package com.mesatech.cloud.catalogo.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class CatalogoKafkaProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final OperationalLogService opLog;
    private final String topicPrioridades;

    public CatalogoKafkaProducer(KafkaTemplate<String, String> kafkaTemplate,
                                 ObjectMapper objectMapper,
                                 OperationalLogService opLog,
                                 @Value("${mesatech.kafka.topics.prioridades:mesatech.catalogo.prioridades}") String topicPrioridades) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.opLog = opLog;
        this.topicPrioridades = topicPrioridades;
    }

    public void publicarPrioridadCambiada(PrioridadNombreCambiadaEvent event) {
        String key = String.valueOf(event.getPrioridadId());
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topicPrioridades, key, payload).whenComplete((result, ex) -> {
                if (ex != null) {
                    opLog.registrar("ERROR", "ms-catalogo", "producer", topicPrioridades, null, null, key,
                            event.getEventId(), "ENVIO_FALLIDO", ex.getMessage());
                } else {
                    opLog.registrar("INFO", "ms-catalogo", "producer", topicPrioridades,
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset(),
                            key, event.getEventId(), "ENVIO_CONFIRMADO",
                            "nombreAnterior=" + event.getNombreAnterior() + " -> nombreNuevo=" + event.getNombreNuevo());
                }
            });
        } catch (JsonProcessingException e) {
            opLog.registrar("ERROR", "ms-catalogo", "producer", topicPrioridades, null, null, key,
                    event.getEventId(), "SERIALIZACION_FALLIDA", e.getMessage());
        }
    }
}
