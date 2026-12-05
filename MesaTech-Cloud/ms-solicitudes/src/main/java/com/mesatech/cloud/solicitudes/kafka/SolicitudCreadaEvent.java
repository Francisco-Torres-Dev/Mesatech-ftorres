package com.mesatech.cloud.solicitudes.kafka;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudCreadaEvent {

    @NotBlank(message = "eventId es obligatorio")
    @Size(min = 5, max = 100, message = "eventId debe tener entre 5 y 100 caracteres")
    private String eventId;

    @NotBlank(message = "eventType es obligatorio")
    @Pattern(regexp = "^SOLICITUD_CREADA$", message = "eventType debe ser SOLICITUD_CREADA")
    private String eventType;

    @NotNull(message = "occurredAt es obligatorio")
    private Instant occurredAt;

    @NotNull(message = "solicitudId es obligatorio")
    @Positive(message = "solicitudId debe ser un entero positivo")
    private Long solicitudId;

    @NotBlank(message = "titulo es obligatorio")
    @Size(min = 3, max = 180, message = "titulo debe tener entre 3 y 180 caracteres")
    private String titulo;

    @NotNull(message = "categoriaId es obligatorio")
    @Positive(message = "categoriaId debe ser positivo")
    private Long categoriaId;

    @NotNull(message = "prioridadId es obligatorio")
    @Positive(message = "prioridadId debe ser positivo")
    private Long prioridadId;

    @NotBlank(message = "prioridadNombre es obligatorio")
    @Pattern(regexp = "(?i)^(BAJA|MEDIA|ALTA|CRITICA)$", message = "prioridadNombre debe ser BAJA, MEDIA, ALTA o CRITICA")
    private String prioridadNombre;

    @NotNull(message = "prioridadNivel es obligatorio")
    @Min(value = 1, message = "prioridadNivel mínimo es 1")
    @Max(value = 4, message = "prioridadNivel máximo es 4")
    private Integer prioridadNivel;
}
