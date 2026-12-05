package com.mesatech.cloud.solicitudes.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "seguimiento_atencion")
@Data
@NoArgsConstructor
public class SeguimientoAtencion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true, length = 100)
    private String eventId;

    @Column(name = "solicitud_id", nullable = false)
    private Long solicitudId;

    @Column(name = "tipo_atencion", nullable = false, length = 30)
    private String tipoAtencion; // PREFERENTE | NORMAL

    @Column(name = "prioridad_nombre", nullable = false, length = 40)
    private String prioridadNombre;

    @Column(name = "topico", nullable = false, length = 100)
    private String topico;

    @Column(name = "particion", nullable = false)
    private Integer particion;

    @Column(name = "offset_msg", nullable = false)
    private Long offsetMsg;

    @Column(name = "procesado_en", nullable = false)
    private Instant procesadoEn = Instant.now();
}
