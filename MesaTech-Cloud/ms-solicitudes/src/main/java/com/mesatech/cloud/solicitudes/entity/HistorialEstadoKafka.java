package com.mesatech.cloud.solicitudes.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "historial_estado_kafka")
@Data
@NoArgsConstructor
public class HistorialEstadoKafka {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true, length = 100)
    private String eventId;

    @Column(name = "solicitud_id", nullable = false)
    private Long solicitudId;

    @Column(name = "estado_anterior", nullable = false, length = 30)
    private String estadoAnterior;

    @Column(name = "estado_nuevo", nullable = false, length = 30)
    private String estadoNuevo;

    @Column(name = "estado_atencion", nullable = false, length = 40)
    private String estadoAtencion; // SALIO_DE_ATENCION | EN_SEGUIMIENTO

    @Column(name = "observacion", length = 500)
    private String observacion;

    @Column(name = "topico", nullable = false, length = 100)
    private String topico;

    @Column(name = "particion", nullable = false)
    private Integer particion;

    @Column(name = "offset_msg", nullable = false)
    private Long offsetMsg;

    @Column(name = "procesado_en", nullable = false)
    private Instant procesadoEn = Instant.now();
}
