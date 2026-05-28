# Pharma Microservices Platform

A modern, reactive, event-driven microservices platform built for the pharmaceutical domain. It demonstrates industrial-grade patterns including CQRS, Transactional Outbox, Hexagonal Architecture, and full Observability using a 100% free and open-source stack.

## Architecture

```text
                                     [ Web / Mobile Clients ]
                                                | (JWT Auth)
                                                v
                                  +-----------------------------+
                                  | Spring Cloud API Gateway    | (Port 8080)
                                  +-----------------------------+
                                        /                  \
                                       /                    \
  +--------------------------+        /                      \        +--------------------------+
  |    drug-catalog-service  |<------/                        \------>|      order-service       |
  |    (Reactive REST API)   |                                        |  (CQRS / Event-Driven)   |
  |     (Port 8081)          |                                        |       (Port 8082)        |
  +--------------------------+                                        +--------------------------+
             |                                                                     |
             v                                                                     v
  [ MySQL (catalog_db) ] <----------+                                    [ MySQL (order_db) ]
  [ Redis Cache ]                    \                                             |
                                      \       +----------------+                   |
                                       \----->|  Apache Kafka  |<------------------+
                                              |  (KRaft Mode)  |
  +--------------------------+         /----->+----------------+
  | fugu-integration-service |        /
  |  (gRPC / Hexagonal)      |<------+
  |     (Port 8083)          |
  +--------------------------+
             |
             v
   [ MySQL (fugu_db) ]
             |
             v (gRPC)
   [ External Fugu System ]
```

## Tech Stack
- **Language**: Java 17
- **Framework**: Spring Boot 3.2.x, Spring Cloud 2023.x
- **Data**: MySQL 8, Redis, Spring Data JPA, Flyway
- **Messaging**: Apache Kafka 3.6
- **RPC**: gRPC, Protobuf
- **API**: Spring WebFlux
- **Resilience**: Resilience4j
- **Observability**: Prometheus, Grafana, Jaeger, ELK Stack, Micrometer Tracing
- **Security**: JJWT

## Local Development Setup

### Prerequisites
- JDK 17+
- Docker and Docker Compose
- Maven

### Steps to Run

1. **Start the Infrastructure**
   ```bash
   chmod +x ./scripts/local-dev-setup.sh
   ./scripts/local-dev-setup.sh
   ```
   This script will:
   - Create docker networks
   - Start the monitoring stack (Prometheus, Grafana, ELK, Jaeger)
   - Start MySQL, Redis, Kafka
   - Initialize Kafka topics
   - Compile all services using Maven
   - Start Discovery Server, Config Server, API Gateway, and all 3 microservices.

2. **Accessing Services**
   - API Gateway: `http://localhost:8080`
   - Eureka Dashboard: `http://localhost:8761`
   - Grafana: `http://localhost:3000` (admin/admin)
   - Prometheus: `http://localhost:9090`
   - Jaeger UI: `http://localhost:16686`
   - Kibana: `http://localhost:5601`

### Running Individual Services
You can run services individually from your IDE. Ensure MySQL, Redis, and Kafka are running via Docker:
```bash
docker-compose up -d mysql redis kafka
```
Then run the main application classes in this order:
1. `DiscoveryServerApplication`
2. `ConfigServerApplication`
3. `ApiGatewayApplication`
4. Microservices (`DrugCatalogApplication`, `OrderServiceApplication`, `FuguApplication`)

## Design Patterns Used
- **Transactional Outbox**: Implemented in `order-service` to reliably publish events after DB commits.
- **Idempotent Consumers**: Checked via `processed_events` table before processing any Kafka event.
- **Hexagonal Architecture**: Used in `drug-catalog-service` and `fugu-integration-service`.
- **CQRS**: Separated Command and Query models in `order-service`.
- **Circuit Breaker**: Used via Resilience4j for external gRPC calls.
