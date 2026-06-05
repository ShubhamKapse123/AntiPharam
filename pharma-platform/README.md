# Enterprise Pharmaceutical Management Platform (AntiPharma)

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![React](https://img.shields.io/badge/React-18-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)
![Kafka](https://img.shields.io/badge/Apache_Kafka-231F20?style=for-the-badge&logo=apache-kafka&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-00000F?style=for-the-badge&logo=mysql&logoColor=white)

An industry-grade, event-driven microservices platform designed for the pharmaceutical supply chain. This project demonstrates high scalability, distributed transaction management, fault tolerance, and modern UI/UX practices.

---

## 📚 Documentation

Detailed documentation has been split into specific topics for easier reading:

- **[Architecture & Domain Overview](docs/architecture.md)**: Learn about the Hexagonal Architecture, Saga Orchestration, and the end-to-end request flow for order fulfillment.
- **[Local Setup & Configuration](docs/local-setup.md)**: Step-by-step instructions for running the microservices ecosystem locally using Docker, Java 17, and Node.js.

---

## 🚀 Quick Start

Ensure you have Docker, Java 17, Maven, and Node.js installed.

1. Start databases and message broker: `docker-compose up -d mysql redis kafka`
2. Build backend: `mvn clean package -DskipTests`
3. Launch ecosystem: `docker-compose up -d --build`
4. Start React UI in `/frontend`: `npm install && npm run dev`

Visit [http://localhost:5173](http://localhost:5173) and log in with `admin` / `admin123`. For more details, see the [Local Setup Guide](docs/local-setup.md).
