#!/bin/bash

# Start All Microservices
ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo "========================================="
echo "  Starting Shipment Tracking System"
echo "========================================="

# Step 1: Kafka + Zookeeper
echo ""
echo "[1/6] Starting Kafka + Zookeeper..."
docker-compose -f "$ROOT_DIR/docker-compose.yml" up -d zookeeper kafka
sleep 5

# Step 2: Eureka Server
echo "[2/6] Starting Eureka Server (port 8761)..."
cd "$ROOT_DIR/eureka-server" && mvn spring-boot:run -q &
echo "  Waiting for Eureka to be ready..."
until curl -s http://localhost:8761 > /dev/null 2>&1; do sleep 2; done
echo "  Eureka is UP!"

# Step 3: Order Service
echo "[3/6] Starting Order Service (port 8081)..."
cd "$ROOT_DIR/order-service" && mvn spring-boot:run -q &

# Step 4: Shipment Service
echo "[4/6] Starting Shipment Service (port 8082)..."
cd "$ROOT_DIR/shipment-service" && mvn spring-boot:run -q &

# Step 5: API Gateway
echo "[5/6] Starting API Gateway (port 8080)..."
cd "$ROOT_DIR/api-gateway" && mvn spring-boot:run -q &

# Step 6: Frontend
echo "[6/6] Starting Frontend (port 3000)..."
cd "$ROOT_DIR/frontend" && npm run dev &

sleep 10
echo ""
echo "========================================="
echo "  All services started!"
echo "========================================="
echo "  Frontend:    http://localhost:3000"
echo "  API Gateway: http://localhost:8080"
echo "  Eureka:      http://localhost:8761"
echo "========================================="
echo ""
echo "Press Ctrl+C to stop all services."
wait
