package com.mesatech.cloud.catalogo.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "auditoria_prioridades_kafka")
@Data
@NoArgsConstructor
public class AuditoriaPrioridadKafka {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true, length = 100)
    private String eventId;

    @Column(name = "prioridad_id", nullable = false)
    private Long prioridadId;

    @Column(name = "nombre_anterior", nullable = false, length = 80)
    private String nombreAnterior;

    @Column(name = "nombre_nuevo", nullable = false, length = 80)
    private String nombreNuevo;

    @Column(name = "clasificacion", nullable = false, length = 40)
    private String clasificacion; // CORRECCION_FORMATO | REQUIERE_REVISION

    @Column(name = "requiere_revision", nullable = false)
    private boolean requiereRevision;

    @Column(name = "topico", nullable = false, length = 100)
    private String topico;

    @Column(name = "particion", nullable = false)
    private Integer particion;

    @Column(name = "offset_msg", nullable = false)
    private Long offsetMsg;

    @Column(name = "procesado_en", nullable = false)
    private Instant procesadoEn = Instant.now();
}
