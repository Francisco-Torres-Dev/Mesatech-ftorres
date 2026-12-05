# MesaTech Cloud — Evaluación Parcial N.° 3 (Seguimiento Operativo con Apache Kafka)
**Asignatura:** Desarrollo Cloud Native I (DSY1107)  
**Integrantes:** Francisco Torres — Kevin Mesías  
**Repositorio GitHub:** [https://github.com/Francisco-Torres-Dev/Mesatech-ftorres](https://github.com/Francisco-Torres-Dev/Mesatech-ftorres)

---

## 1. Arquitectura en la Nube (6 EC2 + 2 RDS + API Gateway)

| Nodo / Recurso | Tipo / Motor | IP Pública (Elastic IP) | IP Privada | Puerto(s) | Propietario / Rol |
|---|---|---|---|---|---|
| **MesaTech-EC2-1-Frontend** | Ubuntu 24.04 + Nginx | `3.213.18.240` (Fija) | `172.31.42.110` | `80` | React 18 SPA + MSAL (Entra ID) |
| **MesaTech-EC2-2-BFF** | Spring Boot 3.3.4 | `18.204.49.141` (Fija) | `172.31.32.233` | `8080` | BFF OAuth2 Resource Server (`/v1`, `/v2`) |
| **MesaTech-EC2-3-Catalogo** | Spring Boot 3.3.4 | `3.218.68.92` (Fija) | `172.31.40.127` | `8081` | `ms-catalogo`: RabbitMQ Pub + Kafka Pub/Cons |
| **MesaTech-EC2-4-Solicitudes** | Spring Boot 3.3.4 | `98.88.144.28` (Fija) | `172.31.43.176` | `8082` | `ms-solicitudes`: RabbitMQ Cons + Kafka Pub/Cons |
| **MesaTech-EC2-5-RabbitMQ** | Docker RabbitMQ 3.13 | `54.227.129.249` (Fija) | `172.31.46.165` | `5672`, `15672` | Broker AMQP (Categorías EP2) |
| **MesaTech-EC2-6-Kafka** | Docker Apache Kafka 3.8 | `35.173.189.150` | `172.31.47.221` | `9092`, `8088` | Broker Kafka KRaft + Kafka UI |
| **mesatech-rds-catalogo** | RDS PostgreSQL 16.11 | Privado (VPC) | — | `5432` | Exclusivo de `ms-catalogo` |
| **mesatech-rds-solicitudes** | RDS PostgreSQL 16.11 | Privado (VPC) | — | `5432` | Exclusivo de `ms-solicitudes` |
| **AWS HTTP API Gateway** | `5pkd5whncc` | `https://5pkd5whncc.execute-api.us-east-1.amazonaws.com` | — | `443` | JWT Authorizer (Entra ID) + CORS |

---

## 2. Tópicos Apache Kafka y Grupos Consumidores (3 Particiones cada uno)

| Tópico | Particiones | Key elegida | Productor | Grupo Consumidor (`concurrency=3`) | Regla de Negocio / Persistencia RDS |
|---|---|---|---|---|---|
| `mesatech.solicitudes.creadas` | `3` | `solicitudId` | `ms-solicitudes` | `ms-solicitudes-seguimiento-group` | `ALTA`/`CRITICA` → `PREFERENTE`; demás → `NORMAL` (`seguimiento_atencion`) |
| `mesatech.solicitudes.estado` | `3` | `solicitudId` | `ms-solicitudes` | `ms-solicitudes-historial-group` | `RESUELTA`/`CERRADA` → `SALIO_DE_ATENCION`; demás → `EN_SEGUIMIENTO` (`historial_estado_kafka`) |
| `mesatech.catalogo.prioridades` | `3` | `prioridadId` | `ms-catalogo` | `ms-catalogo-auditoria-group` | Solo mayúsculas/espacios → `CORRECCION_FORMATO`; otro cambio → `REQUIERE_REVISION` (`auditoria_prioridades_kafka`) |
| `mesatech.eventos.dlq` | `3` | Misma key | Ambos listeners | Tópico auxiliar de errores | Eventos rechazados por validación DTO o tras 3 reintentos acotados (`FixedBackOff(1000ms, 3)`) |

---

## 3. Archivos Entregados en `documentos_para_ev3/`
- `contratos_json/`: 6 archivos JSON de prueba (1 válido y 1 inválido por tópico).
- `operacion.jsonl`: Registro operativo estructurado UTC real exportado desde EC2-3 y EC2-4.
- `INFORME_EP3_MesaTech.docx`: Informe completo con evidencias reales, tablas de lag y análisis de concurrencia 1 vs 3.
- `MesaTech-Frontend.zip`: Frontend React actualizado apuntando al nuevo API Gateway (`5pkd5whncc`).

---

## 4. Comandos Útiles para la Defensa en Vivo

```bash
# 1. Ver tópicos y particiones en Kafka (EC2-6)
sudo docker exec mesatech-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --describe

# 2. Ver grupos consumidores, asignaciones y Consumer Lag
sudo docker exec mesatech-kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group ms-solicitudes-seguimiento-group
sudo docker exec mesatech-kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group ms-solicitudes-historial-group
sudo docker exec mesatech-kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group ms-catalogo-auditoria-group

# 3. Buscar un eventId en operacion.jsonl
grep "evt-sol-demo-001" /home/ubuntu/operacion.jsonl
```
