package com.mesatech.cloud.solicitudes.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class OperationalLogService {
    private static final Logger log = LoggerFactory.getLogger(OperationalLogService.class);
    private final ObjectMapper objectMapper;
    private final Path logFilePath;

    public OperationalLogService(ObjectMapper objectMapper,
                                 @Value("${mesatech.operacion.log-path:/home/ubuntu/operacion.jsonl}") String logPath) {
        this.objectMapper = objectMapper;
        this.logFilePath = Path.of(logPath);
    }

    public synchronized void registrar(String level,
                                       String service,
                                       String group,
                                       String topic,
                                       Integer partition,
                                       Long offset,
                                       String key,
                                       String eventId,
                                       String resultado,
                                       String detalle) {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("timestampUtc", Instant.now().toString());
        entry.put("level", level);
        entry.put("service", service);
        entry.put("group", group);
        entry.put("topic", topic);
        entry.put("partition", partition);
        entry.put("offset", offset);
        entry.put("key", key);
        entry.put("eventId", eventId);
        entry.put("resultado", resultado);
        if (detalle != null && !detalle.isBlank()) {
            entry.put("detalle", detalle);
        }
        try {
            String jsonLine = objectMapper.writeValueAsString(entry);
            if ("ERROR".equals(level) || "WARN".equals(level)) {
                log.warn("[OPERACION_KAFKA] {}", jsonLine);
            } else {
                log.info("[OPERACION_KAFKA] {}", jsonLine);
            }
            if (logFilePath.getParent() != null) {
                Files.createDirectories(logFilePath.getParent());
            }
            Files.writeString(logFilePath, jsonLine + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            log.error("No se pudo escribir en operacion.jsonl: {}", e.getMessage());
        }
    }
}
