#!/bin/bash

echo "Waiting for Kafka to be ready..."
sleep 20

echo "Creating Kafka topics..."

docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.order.created --partitions 6 --replication-factor 1 --if-not-exists
docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.order.approved --partitions 6 --replication-factor 1 --if-not-exists
docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.order.fulfilled --partitions 6 --replication-factor 1 --if-not-exists
docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.order.cancelled --partitions 3 --replication-factor 1 --if-not-exists
docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.order.failed --partitions 3 --replication-factor 1 --if-not-exists

docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.inventory.reserved --partitions 6 --replication-factor 1 --if-not-exists
docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.inventory.released --partitions 6 --replication-factor 1 --if-not-exists

docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.fugu.events.inbound --partitions 3 --replication-factor 1 --if-not-exists
docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.fugu.events.outbound --partitions 3 --replication-factor 1 --if-not-exists

docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.order.created.DLT --partitions 3 --replication-factor 1 --if-not-exists
docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.fugu.events.DLT --partitions 3 --replication-factor 1 --if-not-exists

# Payment topics
docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.payment.completed --partitions 3 --replication-factor 1 --if-not-exists
docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.payment.failed --partitions 3 --replication-factor 1 --if-not-exists
docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.payment.compensate --partitions 3 --replication-factor 1 --if-not-exists

# Saga compensation topics
docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.inventory.reservation.failed --partitions 3 --replication-factor 1 --if-not-exists
docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.inventory.compensate --partitions 3 --replication-factor 1 --if-not-exists

# Notification topics
docker exec -t pharma-kafka kafka-topics.sh --create --bootstrap-server localhost:9092 --topic pharma.notification.send --partitions 3 --replication-factor 1 --if-not-exists

echo "Topics created successfully."
docker exec -t pharma-kafka kafka-topics.sh --list --bootstrap-server localhost:9092
