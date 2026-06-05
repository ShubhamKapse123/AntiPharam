# Architecture and Domain Overview

## 🏥 Business Domain Overview

The **AntiPharma Platform** addresses the complex challenges of the pharmaceutical supply chain, specifically focusing on distributed order fulfillment. In the medical sector, fulfilling an order requires strict adherence to inventory locking, verified payment gateways, and real-time notifications. 

To solve this, the platform is divided into specialized microservices. It utilizes an **Orchestration-based Saga Pattern** to ensure data consistency across isolated databases without relying on slow Two-Phase Commits (2PC). If a payment declines, the platform automatically fires compensating transactions to release reserved medical inventory back into the supply chain.

## ⚙️ Technology Stack

### Backend & Architecture
* **Architecture:** Hexagonal Architecture (Ports and Adapters), Event-Driven Microservices
* **Core Framework:** Java 17, Spring Boot 3.x
* **API Gateway:** Spring Cloud Gateway
* **Service Registry & Discovery:** Netflix Eureka
* **Centralized Configuration:** Spring Cloud Config
* **Security:** Stateless JWT (JSON Web Tokens) with BCrypt hashing
* **Event Broker:** Apache Kafka (Pub/Sub messaging)
* **Databases:** MySQL 8 (Persistent storage per microservice), Redis

### Resilience & Fault Tolerance
* **Library:** Resilience4j
* **Patterns Implemented:** Circuit Breaker, Exponential Retry, Bulkhead Thread Isolation, Rate Limiter

### Frontend
* **Core:** React 18 (SPA), TypeScript, Vite
* **State Management:** Zustand (Client State), React Query (Server State / Caching)
* **Networking:** Axios with Request Interceptors
* **Styling:** Custom CSS Variables, Glassmorphism, Dark Mode Support, SCSS Modules

## 🔄 End-to-End Request Flow (Order Fulfillment)

When a user places an order via the React interface, the following distributed workflow executes:

1. **Client Request:** The React App intercepts the request, attaches the user's JWT token via Axios, and sends it to the API Gateway.
2. **Gateway Verification:** The Spring Cloud Gateway intercepts the request using `JwtAuthFilter`, verifies the cryptographic signature of the JWT, and forwards the request to the `order-service` with an injected `X-User-Id` header.
3. **Order Initialization:** The `order-service` saves the order in `PENDING` state and initializes the `OrderSagaOrchestrator`.
4. **Inventory Reservation:** The Orchestrator publishes an `OrderCreatedEvent` to Kafka. The `drug-catalog-service` consumes this, reserves the medical stock, and replies with an `InventoryReservedEvent`.
5. **Payment Processing:** The `payment-service` consumes the reserved event and attempts to process the payment (simulated with a 20% failure rate to demonstrate fault tolerance).
6. **Saga Resolution:** 
   * **Happy Path:** Payment succeeds. The Orchestrator updates the order to `COMPLETED`.
   * **Compensation Path:** Payment fails. The Orchestrator publishes an `InventoryCompensateCommand`. The `drug-catalog-service` consumes this and releases the reserved stock back to the inventory. The order is marked as `FAILED`.
7. **Notification:** The `notification-service` asynchronously alerts the user of the final status.
