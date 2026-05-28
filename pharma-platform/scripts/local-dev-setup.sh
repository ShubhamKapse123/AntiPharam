#!/bin/bash

echo "Starting Pharma Platform Local Development Environment..."

# Create necessary directories
mkdir -p prometheus
mkdir -p logstash

# Ensure Podman socket is running for docker-compose compatibility
systemctl --user start podman.socket || true
export DOCKER_HOST="unix:///run/user/$(id -u)/podman/podman.sock"

# Create network
docker network create pharma-network || true

# Start infra and monitoring
echo "Starting monitoring stack..."
docker-compose -f docker-compose.monitoring.yml up -d

echo "Starting databases and messaging..."
docker-compose up -d mysql redis kafka

echo "Waiting for core infrastructure..."
sleep 15

# Initialize Kafka topics
chmod +x ./scripts/init-kafka-topics.sh
./scripts/init-kafka-topics.sh

echo "Building services..."
mvn clean install -DskipTests

echo "Starting all services..."
docker-compose up -d

echo "Platform is starting up! Check gateway at http://localhost:8080"
