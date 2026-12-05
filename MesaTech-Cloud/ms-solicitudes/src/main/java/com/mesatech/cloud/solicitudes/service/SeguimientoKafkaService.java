package com.mesatech.cloud.solicitudes.service;

import com.mesatech.cloud.solicitudes.entity.HistorialEstadoKafka;
import com.mesatech.cloud.solicitudes.entity.SeguimientoAtencion;
import com.mesatech.cloud.solicitudes.kafka.OperationalLogService;
import com.mesatech.cloud.solicitudes.kafka.SolicitudCreadaEvent;
import com.mesatech.cloud.solicitudes.kafka.SolicitudEstadoCambiadoEvent;
import com.mesatech.cloud.solicitudes.repository.HistorialEstadoKafkaRepository;
import com.mesatech.cloud.solicitudes.repository.SeguimientoAtencionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class SeguimientoKafkaService {

    private final SeguimientoAtencionRepository seguimientoRepo;
    private final HistorialEstadoKafkaRepository historialRepo;
    private final OperationalLogService opLog;

    public SeguimientoKafkaService(SeguimientoAtencionRepository seguimientoRepo,
                                   HistorialEstadoKafkaRepository historialRepo,
                                   OperationalLogService opLog) {
        this.seguimientoRepo = seguimientoRepo;
        this.historialRepo = historialRepo;
        this.opLog = opLog;
    }

    @Transactional
    public SeguimientoAtencion procesarSolicitudCreada(SolicitudCreadaEvent event,
                                                       String topic,
                                                       int partition,
                                                       long offset,
                                                       String key,
                                                       String groupId) {
        return seguimientoRepo.findByEventId(event.getEventId()).orElseGet(() -> {
            boolean esPreferente = "ALTA".equalsIgnoreCase(event.getPrioridadNombre())
                    || "CRITICA".equalsIgnoreCase(event.getPrioridadNombre())
                    || (event.getPrioridadNivel() != null && event.getPrioridadNivel() >= 3);
            String tipoAtencion = esPreferente ? "PREFERENTE" : "NORMAL";

            SeguimientoAtencion seg = new SeguimientoAtencion();
            seg.setEventId(event.getEventId());
            seg.setSolicitudId(event.getSolicitudId());
            seg.setTipoAtencion(tipoAtencion);
            seg.setPrioridadNombre(event.getPrioridadNombre().toUpperCase());
            seg.setTopico(topic);
            seg.setParticion(partition);
            seg.setOffsetMsg(offset);
            seg.setProcesadoEn(Instant.now());

            SeguimientoAtencion saved = seguimientoRepo.save(seg);
            opLog.registrar("INFO", "ms-solicitudes", groupId, topic, partition, offset, key,
                    event.getEventId(), "PROCESADO_OK",
                    "tipoAtencion=" + tipoAtencion + ", solicitudId=" + event.getSolicitudId());
            return saved;
        });
    }

    @Transactional
    public HistorialEstadoKafka procesarCambioEstado(SolicitudEstadoCambiadoEvent event,
                                                     String topic,
                                                     int partition,
                                                     long offset,
                                                     String key,
                                                     String groupId) {
        return historialRepo.findByEventId(event.getEventId()).orElseGet(() -> {
            boolean salioAtencion = "RESUELTA".equalsIgnoreCase(event.getEstadoNuevo())
                    || "CERRADA".equalsIgnoreCase(event.getEstadoNuevo());
            String estadoAtencion = salioAtencion ? "SALIO_DE_ATENCION" : "EN_SEGUIMIENTO";

            HistorialEstadoKafka hist = new HistorialEstadoKafka();
            hist.setEventId(event.getEventId());
            hist.setSolicitudId(event.getSolicitudId());
            hist.setEstadoAnterior(event.getEstadoAnterior().toUpperCase());
            hist.setEstadoNuevo(event.getEstadoNuevo().toUpperCase());
            hist.setEstadoAtencion(estadoAtencion);
            hist.setObservacion(event.getObservacion());
            hist.setTopico(topic);
            hist.setParticion(partition);
            hist.setOffsetMsg(offset);
            hist.setProcesadoEn(Instant.now());

            HistorialEstadoKafka saved = historialRepo.save(hist);
            opLog.registrar("INFO", "ms-solicitudes", groupId, topic, partition, offset, key,
                    event.getEventId(), "PROCESADO_OK",
                    "estadoAtencion=" + estadoAtencion + ", " + event.getEstadoAnterior() + "->" + event.getEstadoNuevo());
            return saved;
        });
    }

    public List<SeguimientoAtencion> listarSeguimiento() {
        return seguimientoRepo.findAllByOrderByIdDesc();
    }

    public List<HistorialEstadoKafka> listarHistorial() {
        return historialRepo.findAllByOrderByIdDesc();
    }
}
