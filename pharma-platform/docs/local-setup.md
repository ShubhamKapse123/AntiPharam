# Local Setup and Configuration

## 🛠️ Prerequisites

To run this platform locally, ensure you have the following installed:
* **Docker Desktop** (or Docker Engine + Docker Compose)
* **Java Development Kit (JDK) 17**
* **Apache Maven 3.8+**
* **Node.js 18+** & NPM

## 🚀 Local Installation & Setup

### 1. Start Infrastructure (Databases & Message Broker)
Navigate to the root directory and start the necessary infrastructure containers:
```bash
docker-compose up -d mysql redis kafka
```
*Wait 30-60 seconds for Kafka and MySQL to fully initialize.*

### 2. Build Backend Microservices
Compile all Spring Boot services and skip tests for a faster build:
```bash
mvn clean package -DskipTests
```

### 3. Launch the Backend Ecosystem
Start the Discovery Server, API Gateway, and all core microservices:
```bash
docker-compose up -d --build
```
*Note: Service discovery takes a moment. You can monitor the Eureka dashboard to see when services become available.*

### 4. Start the React Frontend
Open a new terminal window, navigate to the `frontend` directory, install dependencies, and start the Vite dev server:
```bash
cd frontend
npm install
npm run dev
```
The application will be available at: **[http://localhost:5173](http://localhost:5173)**
* **Admin Credentials:** `admin` / `admin123`

## 📊 Local Configuration & Monitoring

### Service Ports Mapping

| Service | Local Port | Context / Purpose |
|---------|------------|-------------------|
| **API Gateway** | `8080` | Main entry point for all frontend traffic |
| **Eureka Discovery** | `8761` | Service Registry Dashboard |
| **Config Server** | `8888` | Centralized Configuration |
| **Auth Service** | `8086` | Identity & JWT Issuer |
| **Drug Catalog** | `8081` | Inventory Management |
| **Order Service** | `8082` | Saga Orchestrator & Orders |
| **Payment Service** | `8084` | Payment Processing Mock |
| **Notifications** | `8085` | Event Alerts |
| **React UI** | `5173` | Frontend Portal |

### Monitoring & Observability
* **Service Discovery Dashboard:** Visit `http://localhost:8761` to view all registered microservices and their health status via Netflix Eureka.
* **Health Checks (Actuator):** Every service exposes its health via Spring Boot Actuator. Example: `http://localhost:8082/actuator/health`.
* **Container Logs:** To debug a specific service, use Docker logs. Example: `docker logs -f pharma-order-service`.
