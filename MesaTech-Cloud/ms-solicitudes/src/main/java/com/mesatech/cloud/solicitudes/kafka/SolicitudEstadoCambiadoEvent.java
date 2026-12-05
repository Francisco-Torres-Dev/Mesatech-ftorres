package com.mesatech.cloud.solicitudes.kafka;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudEstadoCambiadoEvent {

    @NotBlank(message = "eventId es obligatorio")
    @Size(min = 5, max = 100, message = "eventId debe tener entre 5 y 100 caracteres")
    private String eventId;

    @NotBlank(message = "eventType es obligatorio")
    @Pattern(regexp = "^SOLICITUD_ESTADO_CAMBIADO$", message = "eventType debe ser SOLICITUD_ESTADO_CAMBIADO")
    private String eventType;

    @NotNull(message = "occurredAt es obligatorio")
    private Instant occurredAt;

    @NotNull(message = "solicitudId es obligatorio")
    @Positive(message = "solicitudId debe ser un entero positivo")
    private Long solicitudId;

    @NotBlank(message = "estadoAnterior es obligatorio")
    @Pattern(regexp = "^(CREADA|ASIGNADA|EN_PROCESO|RESUELTA|CERRADA|CANCELADA)$", message = "estadoAnterior no pertenece al dominio de estados")
    private String estadoAnterior;

    @NotBlank(message = "estadoNuevo es obligatorio")
    @Pattern(regexp = "^(CREADA|ASIGNADA|EN_PROCESO|RESUELTA|CERRADA|CANCELADA)$", message = "estadoNuevo no pertenece al dominio de estados")
    private String estadoNuevo;

    @Size(max = 500, message = "observacion no puede superar los 500 caracteres")
    private String observacion;
}
