package com.mesatech.cloud.solicitudes.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "rechazos_kafka_solicitudes")
@Data
@NoArgsConstructor
public class RechazoKafkaSolicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", length = 100)
    private String eventId;

    @Column(name = "topico", nullable = false, length = 100)
    private String topico;

    @Column(name = "particion", nullable = false)
    private Integer particion;

    @Column(name = "offset_msg", nullable = false)
    private Long offsetMsg;

    @Column(name = "record_key", length = 100)
    private String recordKey;

    @Column(name = "campo", nullable = false, length = 100)
    private String campo;

    @Column(name = "motivo", nullable = false, length = 500)
    private String motivo;

    @Column(name = "rechazado_en", nullable = false)
    private Instant rechazadoEn = Instant.now();
}
