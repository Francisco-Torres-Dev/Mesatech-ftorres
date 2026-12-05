# MesaTech Cloud â€” EvaluaciÃ³n Parcial N.Â° 3 (Seguimiento Operativo con Apache Kafka)
**Asignatura:** Desarrollo Cloud Native I (DSY1107)  
**Integrantes:** Francisco Torres â€” Kevin MesÃ­as  
**Repositorio GitHub:** [https://github.com/Francisco-Torres-Dev/Mesatech-ftorres](https://github.com/Francisco-Torres-Dev/Mesatech-ftorres)

---

## 1. Arquitectura en la Nube (6 EC2 + 2 RDS + API Gateway)

| Nodo / Recurso | Tipo / Motor | IP PÃºblica (Elastic IP) | IP Privada | Puerto(s) | Propietario / Rol |
|---|---|---|---|---|---|
| **MesaTech-EC2-1-Frontend** | Ubuntu 24.04 + Nginx | `https://3.213.18.240.sslip.io (IP: 3.213.18.240)` (Fija) | `172.31.42.110` | `80` | React 18 SPA + MSAL (Entra ID) |
| **MesaTech-EC2-2-BFF** | Spring Boot 3.3.4 | `18.204.49.141` (Fija) | `172.31.32.233` | `8080` | BFF OAuth2 Resource Server (`/v1`, `/v2`) |
| **MesaTech-EC2-3-Catalogo** | Spring Boot 3.3.4 | `3.218.68.92` (Fija) | `172.31.40.127` | `8081` | `ms-catalogo`: RabbitMQ Pub + Kafka Pub/Cons |
| **MesaTech-EC2-4-Solicitudes** | Spring Boot 3.3.4 | `98.88.144.28` (Fija) | `172.31.43.176` | `8082` | `ms-solicitudes`: RabbitMQ Cons + Kafka Pub/Cons |
| **MesaTech-EC2-5-RabbitMQ** | Docker RabbitMQ 3.13 | `54.227.129.249` (Fija) | `172.31.46.165` | `5672`, `15672` | Broker AMQP (CategorÃ­as EP2) |
| **MesaTech-EC2-6-Kafka** | Docker Apache Kafka 3.8 | `35.173.189.150` | `172.31.47.221` | `9092`, `8088` | Broker Kafka KRaft + Kafka UI |
| **mesatech-rds-catalogo** | RDS PostgreSQL 16.11 | Privado (VPC) | â€” | `5432` | Exclusivo de `ms-catalogo` |
| **mesatech-rds-solicitudes** | RDS PostgreSQL 16.11 | Privado (VPC) | â€” | `5432` | Exclusivo de `ms-solicitudes` |
| **AWS HTTP API Gateway** | `5pkd5whncc` | `https://5pkd5whncc.execute-api.us-east-1.amazonaws.com` | â€” | `443` | JWT Authorizer (Entra ID) + CORS |

---

## 2. TÃ³picos Apache Kafka y Grupos Consumidores (3 Particiones cada uno)

| TÃ³pico | Particiones | Key elegida | Productor | Grupo Consumidor (`concurrency=3`) | Regla de Negocio / Persistencia RDS |
|---|---|---|---|---|---|
| `mesatech.solicitudes.creadas` | `3` | `solicitudId` | `ms-solicitudes` | `ms-solicitudes-seguimiento-group` | `ALTA`/`CRITICA` â†’ `PREFERENTE`; demÃ¡s â†’ `NORMAL` (`seguimiento_atencion`) |
| `mesatech.solicitudes.estado` | `3` | `solicitudId` | `ms-solicitudes` | `ms-solicitudes-historial-group` | `RESUELTA`/`CERRADA` â†’ `SALIO_DE_ATENCION`; demÃ¡s â†’ `EN_SEGUIMIENTO` (`historial_estado_kafka`) |
| `mesatech.catalogo.prioridades` | `3` | `prioridadId` | `ms-catalogo` | `ms-catalogo-auditoria-group` | Solo mayÃºsculas/espacios â†’ `CORRECCION_FORMATO`; otro cambio â†’ `REQUIERE_REVISION` (`auditoria_prioridades_kafka`) |
| `mesatech.eventos.dlq` | `3` | Misma key | Ambos listeners | TÃ³pico auxiliar de errores | Eventos rechazados por validaciÃ³n DTO o tras 3 reintentos acotados (`FixedBackOff(1000ms, 3)`) |

---

## 3. Archivos Entregados en `documentos_para_ev3/`
- `contratos_json/`: 6 archivos JSON de prueba (1 vÃ¡lido y 1 invÃ¡lido por tÃ³pico).
- `operacion.jsonl`: Registro operativo estructurado UTC real exportado desde EC2-3 y EC2-4.
- `INFORME_EP3_MesaTech.docx`: Informe completo con evidencias reales, tablas de lag y anÃ¡lisis de concurrencia 1 vs 3.
- `MesaTech-Frontend.zip`: Frontend React actualizado apuntando al nuevo API Gateway (`5pkd5whncc`).

---

## 4. Comandos Ãštiles para la Defensa en Vivo

```bash
# 1. Ver tÃ³picos y particiones en Kafka (EC2-6)
sudo docker exec mesatech-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --describe

# 2. Ver grupos consumidores, asignaciones y Consumer Lag
sudo docker exec mesatech-kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group ms-solicitudes-seguimiento-group
sudo docker exec mesatech-kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group ms-solicitudes-historial-group
sudo docker exec mesatech-kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group ms-catalogo-auditoria-group

# 3. Buscar un eventId en operacion.jsonl
grep "evt-sol-demo-001" /home/ubuntu/operacion.jsonl
```

