package com.mesatech.cloud.catalogo.kafka;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrioridadNombreCambiadaEvent {

    @NotBlank(message = "eventId es obligatorio")
    @Size(min = 5, max = 100, message = "eventId debe tener entre 5 y 100 caracteres")
    private String eventId;

    @NotBlank(message = "eventType es obligatorio")
    @Pattern(regexp = "^PRIORIDAD_NOMBRE_CAMBIADO$", message = "eventType debe ser PRIORIDAD_NOMBRE_CAMBIADO")
    private String eventType;

    @NotNull(message = "occurredAt es obligatorio")
    private Instant occurredAt;

    @NotNull(message = "prioridadId es obligatorio")
    @Positive(message = "prioridadId debe ser un entero positivo")
    private Long prioridadId;

    @NotBlank(message = "nombreAnterior es obligatorio")
    @Size(min = 2, max = 80, message = "nombreAnterior debe tener entre 2 y 80 caracteres")
    private String nombreAnterior;

    @NotBlank(message = "nombreNuevo es obligatorio")
    @Size(min = 2, max = 80, message = "nombreNuevo debe tener entre 2 y 80 caracteres")
    private String nombreNuevo;

    @NotNull(message = "nivel es obligatorio")
    @Min(value = 1, message = "nivel mínimo permitido es 1")
    @Max(value = 4, message = "nivel máximo permitido es 4")
    private Integer nivel;
}
