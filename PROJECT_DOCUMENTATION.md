# Spring Ship - Smart Logistics Management System

## Complete Project Documentation

---

## Table of Contents
1. [Project Overview](#1-project-overview)
2. [Architecture Diagram](#2-architecture-diagram)
3. [Technology Stack](#3-technology-stack)
4. [Service Details](#4-service-details)
5. [Communication Patterns](#5-communication-patterns)
6. [Database Design](#6-database-design)
7. [API Reference](#7-api-reference)
8. [Kafka Event Flow](#8-kafka-event-flow)
9. [Design Patterns Used](#9-design-patterns-used)
10. [How to Run](#10-how-to-run)
11. [How to Explain This Project](#11-how-to-explain-this-project)
12. [Interview Q&A](#12-interview-qa)
13. [How This Helps Carriers](#13-how-this-helps-carriers)

---

## 1. Project Overview

**Spring Ship** is a microservices-based logistics management platform built with Spring Boot and Spring Cloud. It manages the complete lifecycle of a shipment - from order placement to delivery - with real-time notifications, AI-powered delivery predictions, and customer feedback collection.

### What This System Does
- Customers place orders for items
- System automatically creates shipments
- Warehouse staff updates shipment status (PENDING → SHIPPED → IN_TRANSIT → DELIVERED)
- Customers receive real-time notifications at every step
- AI predicts delivery times and detects stuck shipments
- After delivery, customers rate the service

### Services Overview

| Service | Port | Purpose |
|---------|------|---------|
| Eureka Server | 8761 | Service Discovery & Registry |
| API Gateway | 8080 | Single Entry Point, Routing, Load Balancing |
| Order Service | 8081 | Order Management (CRUD + Events) |
| Shipment Service | 8082 | Shipment Tracking & Status Updates |
| Notification Service | 8083 | Real-time Notifications (In-App + Email) |
| AI Service | 8084 | Delivery Prediction, Anomaly Detection, Chat |
| Rating Service | 8085 | Customer Feedback & Ratings |
| Frontend | 3000 | React Web UI |

---

## 2. Architecture Diagram

```
                            ┌──────────────────┐
                            │   React Frontend  │
                            │     (Port 3000)   │
                            └────────┬──────────┘
                                     │ HTTP
                            ┌────────▼──────────┐
                            │    API Gateway     │
                            │    (Port 8080)     │
                            │  + Load Balancing  │
                            └────────┬──────────┘
                                     │
              ┌──────────────────────┼──────────────────────┐
              │                      │                      │
    ┌─────────▼────────┐  ┌─────────▼────────┐  ┌─────────▼────────┐
    │  Order Service    │  │ Shipment Service  │  │  Rating Service   │
    │  (Port 8081)      │  │ (Port 8082)       │  │  (Port 8085)      │
    │  + Circuit Breaker│  │                   │  │                   │
    └────────┬─────────┘  └────────┬──────────┘  └───────────────────┘
             │                     │
             │    Kafka Events     │
             ├─────────────────────┤
             │                     │
    ┌────────▼─────────┐  ┌───────▼───────────┐
    │ Notification Svc  │  │   AI Service       │
    │ (Port 8083)       │  │   (Port 8084)      │
    │ Listens to ALL    │  │   Predictions +    │
    │ Kafka events      │  │   Anomaly + Chat   │
    └──────────────────┘  └───────────────────┘

    ┌──────────────────┐
    │  Eureka Server    │  ← All services register here
    │  (Port 8761)      │
    └──────────────────┘

    ┌──────────────────┐
    │  MySQL (3306)     │  ← 5 databases: orderdb, shipmentdb,
    └──────────────────┘     notificationdb, aidb, ratingdb

    ┌──────────────────┐
    │  Kafka (9092)     │  ← Topics: order-events, shipment-events
    └──────────────────┘
```

---

## 3. Technology Stack

| Technology | Version | Purpose |
|-----------|---------|---------|
| Java | 17 | Programming Language |
| Spring Boot | 3.2.5 | Microservice Framework |
| Spring Cloud | 2023.0.1 | Cloud-Native Patterns |
| Netflix Eureka | (via Spring Cloud) | Service Discovery |
| Spring Cloud Gateway | (via Spring Cloud) | API Gateway |
| Spring Data JPA | (via Spring Boot) | Database ORM |
| Apache Kafka | 7.5.0 | Async Messaging |
| MySQL | 8.0 | Relational Database |
| Resilience4j | (via Spring Cloud) | Circuit Breaker |
| OpenFeign | (via Spring Cloud) | Declarative REST Client |
| React | 18.3.1 | Frontend UI |
| Vite | 5.4.10 | Frontend Build Tool |
| Docker & Docker Compose | Latest | Containerization |

---

## 4. Service Details

### 4.1 Eureka Server (Port 8761)

**Purpose:** Service Discovery and Registry

**How it works:**
- Every microservice registers itself with Eureka when it starts
- Services look up other services by name instead of hardcoded URLs
- Enables dynamic scaling - run multiple instances of any service

**Key Files:**
```
eureka-server/
├── src/main/java/com/learning/eurekaserver/
│   └── EurekaServerApplication.java     ← @EnableEurekaServer
└── src/main/resources/
    └── application.yml                  ← port: 8761
```

**Why needed:** Without Eureka, every service would need hardcoded URLs (localhost:8081, localhost:8082). With Eureka, services just say "I want to talk to order-service" and Eureka provides the address.

---

### 4.2 API Gateway (Port 8080)

**Purpose:** Single entry point for all client requests

**How it works:**
- Frontend sends ALL requests to localhost:8080
- Gateway routes to the correct service based on URL path
- Provides load balancing across multiple instances using `lb://` prefix

**Routing Rules:**
| URL Pattern | Routes To |
|------------|-----------|
| `/api/orders/**` | order-service |
| `/api/shipments/**` | shipment-service |
| `/api/notifications/**` | notification-service |
| `/api/ai/**` | ai-service |
| `/api/ratings/**` | rating-service |

**Key Features:**
- CORS support for frontend
- Load balancing (if multiple instances of a service are running)
- Dynamic routing via Eureka

---

### 4.3 Order Service (Port 8081)

**Purpose:** Manages order creation and lifecycle

**Entity - Order:**
```
| Field            | Type          | Description                    |
|-----------------|---------------|--------------------------------|
| id              | Long          | Auto-generated primary key     |
| itemName        | String        | Name of the ordered item       |
| quantity        | int           | Number of items                |
| shippingAddress | String        | Delivery address               |
| status          | OrderStatus   | CREATED, SHIPPED, IN_TRANSIT, DELIVERED |
| createdAt       | LocalDateTime | When order was created         |
| updatedAt       | LocalDateTime | Last update time               |
```

**API Endpoints:**
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/orders` | Create a new order |
| GET | `/api/orders` | List all orders |
| GET | `/api/orders/{id}` | Get order details (includes shipment info) |

**Event Flow:**
1. When order is created → publishes `OrderCreatedEvent` to Kafka topic `order-events`
2. Listens to `shipment-events` topic → updates order status when shipment status changes

**Circuit Breaker (Resilience4j):**
- When fetching shipment info via Feign Client, if shipment-service is down:
  - Circuit breaker activates after 50% failure rate in 10 requests
  - Returns fallback response: "Shipment service temporarily unavailable"
  - Waits 10 seconds before retrying

**Key Classes:**
```
order-service/src/main/java/com/learning/orderservice/
├── OrderServiceApplication.java          ← @SpringBootApplication @EnableFeignClients
├── model/Order.java                      ← JPA Entity
├── dto/OrderRequest.java                 ← Input DTO
├── dto/OrderResponse.java                ← Output DTO (includes ShipmentResponse)
├── dto/ShipmentResponse.java             ← DTO for shipment data from Feign
├── repository/OrderRepository.java       ← JpaRepository
├── service/OrderService.java             ← Business logic
├── controller/OrderController.java       ← REST endpoints
├── client/ShipmentClient.java            ← Feign client interface
├── client/ShipmentClientFallback.java    ← Circuit breaker fallback
├── event/OrderCreatedEvent.java          ← Kafka event DTO
├── event/OrderEventProducer.java         ← Publishes to Kafka
├── event/ShipmentStatusUpdatedEvent.java ← Kafka event DTO
└── event/ShipmentEventConsumer.java      ← Consumes from Kafka
```

---

### 4.4 Shipment Service (Port 8082)

**Purpose:** Manages shipment creation and tracking

**Entity - Shipment:**
```
| Field            | Type            | Description                    |
|-----------------|-----------------|--------------------------------|
| id              | Long            | Auto-generated primary key     |
| orderId         | Long (unique)   | Linked order ID                |
| shippingAddress | String          | Delivery address               |
| status          | ShipmentStatus  | PENDING, SHIPPED, IN_TRANSIT, DELIVERED |
| createdAt       | LocalDateTime   | When shipment was created      |
| updatedAt       | LocalDateTime   | Last update time               |
```

**API Endpoints:**
| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/shipments` | List all shipments |
| GET | `/api/shipments/{id}` | Get shipment by ID |
| GET | `/api/shipments/order/{orderId}` | Get shipment by order ID |
| PUT | `/api/shipments/{id}/status?status=SHIPPED` | Update shipment status |

**Event Flow:**
1. Listens to `order-events` → automatically creates shipment with PENDING status
2. When status is updated → publishes `ShipmentStatusUpdatedEvent` to `shipment-events`

**Key Classes:**
```
shipment-service/src/main/java/com/learning/shipmentservice/
├── ShipmentServiceApplication.java
├── model/Shipment.java
├── dto/ShipmentRequest.java, ShipmentResponse.java
├── repository/ShipmentRepository.java
├── service/ShipmentService.java
├── controller/ShipmentController.java
├── event/OrderCreatedEvent.java
├── event/OrderEventConsumer.java           ← Listens for new orders
├── event/ShipmentStatusUpdatedEvent.java
└── event/ShipmentEventProducer.java        ← Publishes status updates
```

---

### 4.5 Notification Service (Port 8083)

**Purpose:** Real-time notifications for order lifecycle events

**Entity - Notification:**
```
| Field     | Type               | Description                    |
|----------|--------------------|--------------------------------|
| id       | Long               | Auto-generated primary key     |
| orderId  | Long               | Related order ID               |
| message  | String             | Notification text              |
| type     | NotificationType   | ORDER_CREATED, ORDER_SHIPPED, ORDER_IN_TRANSIT, ORDER_DELIVERED |
| channel  | String             | "IN_APP" or "EMAIL"            |
| read     | boolean            | Whether user has read it       |
| createdAt| LocalDateTime      | When notification was created  |
```

**API Endpoints:**
| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/notifications` | Get all notifications |
| GET | `/api/notifications/order/{orderId}` | Get notifications for an order |
| GET | `/api/notifications/unread` | Get unread notifications |
| PUT | `/api/notifications/{id}/read` | Mark single notification as read |
| PUT | `/api/notifications/read-all` | Mark all as read |

**Kafka Consumers (Listens to BOTH topics):**
| Event | Notification Generated |
|-------|----------------------|
| OrderCreatedEvent | "Your order #1 for Laptop (qty: 2) has been placed successfully!" |
| ShipmentStatus = SHIPPED | "Great news! Your order #1 has been shipped!" |
| ShipmentStatus = IN_TRANSIT | "Your order #1 is on the way!" |
| ShipmentStatus = DELIVERED | "Your order #1 has been delivered successfully!" |

---

### 4.6 AI Service (Port 8084)

**Purpose:** Intelligent analytics, predictions, and natural language queries

**Features:**

#### a) Delivery Prediction
Predicts estimated delivery time based on shipping address analysis.

| Address Contains | Estimated Days | Confidence |
|-----------------|----------------|------------|
| Major city (Mumbai, Delhi, NYC, London) | 2-3 | HIGH |
| Rural or long address | 5-7 | LOW |
| Default | 3-5 | MEDIUM |

#### b) Anomaly Detection
Flags shipments stuck in one status too long.

| Stuck Duration | Severity | Action |
|---------------|----------|--------|
| > 7 days | HIGH | ALERT - immediate attention needed |
| > 3 days | MEDIUM | WARNING - monitor closely |
| > 1 day | LOW | Monitor |

#### c) AI Chat
Natural language query system for order tracking.

| User Query | AI Response |
|-----------|-------------|
| "Where is order 5?" | "Order #5: Laptop, Status: SHIPPED, Address: Mumbai" |
| "How many orders?" | "There are 12 total orders in the system" |
| "Show delivered orders" | "8 orders have been delivered" |
| "Status summary" | "CREATED: 2, SHIPPED: 1, IN_TRANSIT: 1, DELIVERED: 8" |

#### d) Dashboard Stats
Real-time overview of the entire system.

**API Endpoints:**
| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/ai/dashboard` | System-wide statistics |
| GET | `/api/ai/predict` | Predictions for all active orders |
| GET | `/api/ai/predict/{orderId}` | Prediction for specific order |
| GET | `/api/ai/anomalies` | Detect stuck/anomalous shipments |
| POST | `/api/ai/chat` | Natural language query |

---

### 4.7 Rating Service (Port 8085)

**Purpose:** Customer feedback and delivery quality tracking

**Entity - Rating:**
```
| Field     | Type          | Description                    |
|----------|---------------|--------------------------------|
| id       | Long          | Auto-generated primary key     |
| orderId  | Long (unique) | One rating per order           |
| stars    | int           | 1-5 star rating                |
| comment  | String        | Optional feedback text         |
| createdAt| LocalDateTime | When rating was submitted      |
```

**API Endpoints:**
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/ratings` | Submit a rating (orderId, stars, comment) |
| GET | `/api/ratings` | List all ratings |
| GET | `/api/ratings/order/{orderId}` | Get rating for specific order |
| GET | `/api/ratings/stats` | Get aggregate statistics (avg, counts per star) |

**Stats Response Example:**
```json
{
  "totalRatings": 15,
  "averageStars": 4.2,
  "fiveStarCount": 8,
  "fourStarCount": 3,
  "threeStarCount": 2,
  "twoStarCount": 1,
  "oneStarCount": 1
}
```

---

### 4.8 Frontend (Port 3000)

**Purpose:** React-based web UI

**Pages:**
| Page | Route | Features |
|------|-------|----------|
| Orders | `/` | List orders, create new orders |
| Order Detail | `/orders/:id` | Order info + linked shipment |
| Shipments | `/shipments` | Track shipments, update status |
| Notifications | `/notifications` | View/read notifications, unread count |
| Ratings | `/ratings` | Submit ratings, view stats |
| AI Dashboard | `/ai` | 4 tabs: Overview, Predictions, Anomalies, Chat |

---

## 5. Communication Patterns

### 5.1 Synchronous Communication (REST + Feign)
```
Frontend → API Gateway → Service A → (Feign Client) → Service B
```
**Used for:** Real-time data fetching (e.g., Order details include Shipment info)
**Protected by:** Resilience4j Circuit Breaker

### 5.2 Asynchronous Communication (Kafka Events)
```
Service A → Kafka Topic → Service B, Service C, Service D
```
**Used for:** Event-driven workflows (order created → shipment created → notification sent)
**Benefit:** Services are decoupled - notification service doesn't need to know about order service

### Complete Event Flow:
```
1. User creates order
   └→ Order Service saves to DB
   └→ Publishes OrderCreatedEvent to "order-events" topic
       ├→ Shipment Service: Creates shipment (PENDING)
       └→ Notification Service: "Your order has been placed!"

2. Staff updates shipment to SHIPPED
   └→ Shipment Service saves to DB
   └→ Publishes ShipmentStatusUpdatedEvent to "shipment-events" topic
       ├→ Order Service: Updates order status to SHIPPED
       ├→ Notification Service: "Your order has been shipped!"
       └→ Rating Service: Logs the event

3. Shipment moves to IN_TRANSIT
   └→ Same flow as above, notifications update

4. Shipment reaches DELIVERED
   └→ Order Service: Status → DELIVERED
   └→ Notification Service: "Your order has been delivered!"
   └→ Rating Service: "Order eligible for rating"
   └→ Customer submits rating
```

---

## 6. Database Design

### Database per Service Pattern
Each microservice has its own isolated database:

| Service | Database | Tables |
|---------|----------|--------|
| Order Service | orderdb | orders |
| Shipment Service | shipmentdb | shipments |
| Notification Service | notificationdb | notifications |
| AI Service | aidb | (uses Feign to query other services) |
| Rating Service | ratingdb | ratings |

### Why separate databases?
- **Independence:** Each service can evolve its schema independently
- **Scalability:** Each DB can be scaled separately
- **Fault isolation:** If ratingdb goes down, orders still work
- **Data ownership:** Each service owns its data

---

## 7. API Reference

### Order Service (8081)
```
POST   /api/orders                    → Create order
GET    /api/orders                    → List all orders
GET    /api/orders/{id}               → Get order + shipment details
```

### Shipment Service (8082)
```
GET    /api/shipments                 → List all shipments
GET    /api/shipments/{id}            → Get shipment by ID
GET    /api/shipments/order/{orderId} → Get shipment by order ID
PUT    /api/shipments/{id}/status?status=SHIPPED → Update status
```

### Notification Service (8083)
```
GET    /api/notifications             → List all notifications
GET    /api/notifications/order/{id}  → Notifications for an order
GET    /api/notifications/unread      → Unread notifications
PUT    /api/notifications/{id}/read   → Mark as read
PUT    /api/notifications/read-all    → Mark all as read
```

### AI Service (8084)
```
GET    /api/ai/dashboard              → System statistics
GET    /api/ai/predict                → All delivery predictions
GET    /api/ai/predict/{orderId}      → Prediction for one order
GET    /api/ai/anomalies              → Detect anomalies
POST   /api/ai/chat                   → AI chat query
```

### Rating Service (8085)
```
POST   /api/ratings                   → Submit rating
GET    /api/ratings                   → List all ratings
GET    /api/ratings/order/{orderId}   → Rating for an order
GET    /api/ratings/stats             → Aggregate stats
```

---

## 8. Kafka Event Flow

### Topics
| Topic | Publisher | Consumers |
|-------|----------|-----------|
| `order-events` | Order Service | Shipment Service, Notification Service |
| `shipment-events` | Shipment Service | Order Service, Notification Service, Rating Service |

### Event DTOs

**OrderCreatedEvent:**
```json
{
  "orderId": 1,
  "itemName": "Laptop",
  "quantity": 2,
  "shippingAddress": "Mumbai, India"
}
```

**ShipmentStatusUpdatedEvent:**
```json
{
  "shipmentId": 1,
  "orderId": 1,
  "status": "SHIPPED"
}
```

### Consumer Groups
| Group ID | Service | Listens To |
|----------|---------|------------|
| order-service-group | Order Service | shipment-events |
| shipment-service-group | Shipment Service | order-events |
| notification-service-group | Notification Service | order-events, shipment-events |
| rating-service-group | Rating Service | shipment-events |
| ai-service-group | AI Service | (reserved for future) |

---

## 9. Design Patterns Used

### 1. Microservices Architecture
- Each service is independently deployable
- Own database, own codebase, own lifecycle
- Can be scaled independently

### 2. API Gateway Pattern
- Single entry point for all clients
- Handles routing, CORS, load balancing
- Frontend doesn't know about internal services

### 3. Service Discovery (Eureka)
- Dynamic service registration and lookup
- No hardcoded URLs between services
- Supports multiple instances of same service

### 4. Event-Driven Architecture (Kafka)
- Services communicate asynchronously via events
- Loose coupling between producer and consumer
- New services can subscribe to existing events without changing producers

### 5. Circuit Breaker Pattern (Resilience4j)
- Prevents cascading failures when a service is down
- Three states: CLOSED (normal), OPEN (failing, returns fallback), HALF-OPEN (testing recovery)
- Configuration:
  - Sliding window: 10 requests
  - Failure threshold: 50%
  - Wait in open state: 10 seconds
  - Timeout: 3 seconds

### 6. Database per Service
- Data isolation and independence
- Each service manages its own schema
- Eventual consistency via Kafka events

### 7. Saga Pattern (Choreography-based)
- Order creation spans multiple services
- Each service listens to events and acts independently
- No central coordinator - events drive the workflow

### 8. Fallback Pattern
- When shipment-service is down, order-service returns a graceful fallback
- User sees "Shipment info temporarily unavailable" instead of an error

### 9. CQRS-lite
- AI Service reads data from other services (query side)
- Order/Shipment services handle writes (command side)

---

## 10. How to Run

### Prerequisites
- Java 17
- Maven 3.9+
- Docker & Docker Compose
- Node.js 18+

### Option 1: Docker Compose (Recommended)
```bash
# From project root
docker-compose up --build
```
This starts everything: MySQL, Kafka, Zookeeper, Eureka, Gateway, all services, and Frontend.

### Option 2: Local Development
```bash
# Terminal 1: Start infrastructure
docker-compose up mysql zookeeper kafka

# Terminal 2: Start Eureka
cd eureka-server && mvn spring-boot:run

# Terminal 3: Start Gateway
cd api-gateway && mvn spring-boot:run

# Terminal 4-8: Start services (each in separate terminal)
cd order-service && mvn spring-boot:run
cd shipment-service && mvn spring-boot:run
cd notification-service && mvn spring-boot:run
cd ai-service && mvn spring-boot:run
cd rating-service && mvn spring-boot:run

# Terminal 9: Start Frontend
cd frontend && npm install && npm run dev
```

### Verify Everything is Running
1. Eureka Dashboard: http://localhost:8761 - All 5 services should be registered
2. Frontend: http://localhost:3000
3. API Gateway: http://localhost:8080/api/orders

### Quick Test Flow
1. Create an order on the Orders page
2. Go to Shipments → see auto-created shipment (PENDING)
3. Update shipment status to SHIPPED, then IN_TRANSIT, then DELIVERED
4. Check Notifications → see all status update notifications
5. Go to Ratings → submit a rating for the delivered order
6. Check AI Dashboard → see stats, predictions, anomalies

---

## 11. How to Explain This Project

### 30-Second Elevator Pitch
> "I built a logistics management platform using Spring Boot microservices. It has 7 services communicating via Kafka and REST. When a customer places an order, a shipment is automatically created, and the customer gets real-time notifications at every step. I added an AI service for delivery predictions and anomaly detection, and a rating system for customer feedback. The system uses Eureka for service discovery, an API Gateway for routing, and Resilience4j circuit breakers for fault tolerance."

### 2-Minute Technical Explanation
> "This is a microservices-based logistics system built with Spring Boot 3.2.5 and Spring Cloud. Let me walk you through the architecture:
>
> **Services:** There are 7 backend services - Order, Shipment, Notification, AI, Rating, plus Eureka Server and API Gateway. Each service has its own MySQL database following the Database-per-Service pattern.
>
> **Communication:** Services communicate in two ways. Synchronous calls use OpenFeign with Resilience4j circuit breakers - for example, when viewing order details, it fetches shipment info. Asynchronous communication uses Apache Kafka - when an order is created, it publishes an event that triggers shipment creation and sends notifications.
>
> **Key patterns I implemented:**
> - Circuit Breaker: If shipment-service goes down, orders still work with a graceful fallback
> - Event-Driven: Kafka enables loose coupling. I can add new services that listen to existing events without changing producers
> - Service Discovery: Eureka enables dynamic routing. I can run multiple instances for scaling
> - API Gateway: Spring Cloud Gateway provides a single entry point with load balancing
>
> **AI Features:** The AI service uses rule-based delivery prediction, anomaly detection for stuck shipments, and a natural language chat interface for order queries.
>
> **Frontend:** React with Vite, connected through the API Gateway. Has pages for orders, shipments, notifications, ratings, and an AI dashboard with tabs."

### Key Points to Emphasize
1. **Event-Driven Architecture** - Not just REST calls, real async Kafka messaging
2. **Fault Tolerance** - Circuit breaker prevents cascading failures
3. **Scalability** - Each service can be scaled independently
4. **Database per Service** - True microservice data isolation
5. **Full Lifecycle** - Order → Shipment → Notification → Rating (complete flow)

---

## 12. Interview Q&A

### Q1: Why microservices instead of monolith?
**A:** "In a logistics system, different parts have different scaling needs. During peak sales, order-service needs more instances, but rating-service doesn't. Microservices let us scale independently. Also, teams can work on different services simultaneously without conflicts."

### Q2: Why Kafka instead of direct REST calls?
**A:** "When an order is created, three things need to happen: create shipment, send notification, log for AI. With REST, if notification-service is down, the order creation would fail. With Kafka, the order is published as an event. If notification-service is down, it processes the event when it comes back up. This is eventual consistency - the system is more resilient."

### Q3: What happens if shipment-service goes down?
**A:** "The circuit breaker activates. Order-service continues working normally. When you view order details, instead of a shipment error, you see 'Shipment info temporarily unavailable'. The circuit breaker monitors a sliding window of 10 requests - if 50% fail, it opens the circuit and waits 10 seconds before trying again."

### Q4: How does service discovery work?
**A:** "Each service registers with Eureka at startup with its name and address. When order-service needs shipment-service, it asks Eureka 'Where is shipment-service?' and gets the address. This means I never hardcode URLs. If I run 3 instances of shipment-service, Eureka knows all their addresses, and the load balancer distributes requests."

### Q5: How does the event flow work?
**A:** "Let me trace a complete order flow:
1. Customer creates order → Order Service saves to MySQL, publishes OrderCreatedEvent to Kafka
2. Shipment Service consumes event → creates shipment with PENDING status
3. Notification Service consumes same event → creates 'Order placed!' notification
4. When staff updates shipment to SHIPPED → publishes ShipmentStatusUpdatedEvent
5. Order Service consumes → updates order status
6. Notification Service consumes → creates 'Order shipped!' notification
7. This continues through IN_TRANSIT and DELIVERED
8. Rating Service hears DELIVERED → marks order as eligible for rating"

### Q6: What is the Circuit Breaker pattern?
**A:** "It's like an electrical circuit breaker. When a downstream service fails repeatedly, instead of continuing to send requests (which wastes resources and causes timeouts), the circuit breaker 'opens' and immediately returns a fallback response. After a cooldown period, it lets a few test requests through (half-open state). If they succeed, it closes and resumes normal operation."

### Q7: How would you add a new service?
**A:** "Very easy - that's the beauty of this architecture:
1. Create a Spring Boot service with Eureka client dependency
2. Register with Eureka (just add the config)
3. Add a route in API Gateway
4. Add Kafka consumers if it needs to listen to events
5. Add to docker-compose.yml
No changes needed to existing services."

### Q8: How is AI implemented?
**A:** "The AI service uses rule-based algorithms for predictions and anomaly detection. For delivery prediction, it analyzes the shipping address - metro cities get 2-3 day estimates, rural areas 5-7 days. For anomaly detection, it checks how long each shipment has been in its current status - anything stuck over 7 days is flagged as HIGH severity. The chat feature uses keyword matching to understand user queries about orders."

### Q9: What's the Database-per-Service pattern?
**A:** "Each microservice owns its database. Order Service has orderdb, Shipment has shipmentdb, etc. No service directly accesses another service's database. If order-service needs shipment data, it uses the Feign client or Kafka events. This ensures:
- Services can change their schema without breaking others
- Each database can be scaled independently
- Data ownership is clear"

### Q10: How do you handle data consistency across services?
**A:** "We use eventual consistency via Kafka events. When an order is created, the shipment doesn't exist yet - but within milliseconds, the Kafka event triggers shipment creation. There's a brief window where the order exists but shipment doesn't, but this is acceptable for our use case. This is the Saga pattern (choreography-based) - each service acts on events independently."

---

## 13. How This Helps Carriers

### What are Carriers?
Carriers are logistics/delivery companies - from large enterprises like FedEx, DHL, and UPS to regional companies like Delhivery, BlueDart, or local courier services.

### Problems This System Solves

| Carrier Problem | Our Solution |
|----------------|-------------|
| Orders scattered across channels | **Order Service** - Centralized order management with API |
| No visibility into shipment location | **Shipment Service** - Real-time status tracking |
| Customers calling "Where is my order?" | **Notification Service** - Auto-updates at every step |
| Delayed shipments go unnoticed | **AI Anomaly Detection** - Flags stuck shipments automatically |
| Cannot predict delivery dates | **AI Prediction** - Estimated delivery based on address analysis |
| No customer satisfaction data | **Rating Service** - Collect and analyze feedback |
| System crashes when one component fails | **Circuit Breaker** - Graceful degradation |
| Cannot handle peak traffic | **Load Balancer + Eureka** - Scale services horizontally |
| Single point of failure | **Microservices** - Each service is independent |

### Real-World Impact

**Before this system:**
- Manual order tracking in spreadsheets
- Customers call support for status updates
- Delayed shipments discovered only when customers complain
- No data on delivery quality
- System downtime affects everything

**After this system:**
- Automated order → shipment → delivery workflow
- Customers receive proactive notifications
- AI flags delays before customers complain
- Rating data drives quality improvement
- If one service goes down, others continue working

### Scalability for Growth
```
Small carrier (100 orders/day):
  → 1 instance of each service
  → Single MySQL server
  → Basic Kafka setup

Medium carrier (10,000 orders/day):
  → 3 instances of order-service
  → 2 instances of shipment-service
  → Dedicated MySQL per service
  → Kafka cluster with 3 brokers

Large carrier (100,000+ orders/day):
  → Kubernetes deployment
  → Auto-scaling based on load
  → MySQL read replicas
  → Kafka with partitioning for parallel processing
```

---

## Project Structure (Complete)

```
Spring_ship/
├── pom.xml                          ← Parent POM (modules list)
├── docker-compose.yml               ← All services containerized
├── PROJECT_DOCUMENTATION.md         ← This file
│
├── eureka-server/                   ← Service Discovery (Port 8761)
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/learning/eurekaserver/
│       └── EurekaServerApplication.java
│
├── api-gateway/                     ← API Gateway (Port 8080)
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/
│       ├── java/com/learning/apigateway/
│       │   └── ApiGatewayApplication.java
│       └── resources/application.yml     ← Routes config
│
├── order-service/                   ← Order Management (Port 8081)
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/learning/orderservice/
│       ├── OrderServiceApplication.java
│       ├── model/Order.java
│       ├── dto/OrderRequest.java, OrderResponse.java, ShipmentResponse.java
│       ├── repository/OrderRepository.java
│       ├── service/OrderService.java
│       ├── controller/OrderController.java
│       ├── client/ShipmentClient.java, ShipmentClientFallback.java
│       └── event/OrderCreatedEvent.java, OrderEventProducer.java,
│              ShipmentStatusUpdatedEvent.java, ShipmentEventConsumer.java
│
├── shipment-service/                ← Shipment Tracking (Port 8082)
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/learning/shipmentservice/
│       ├── ShipmentServiceApplication.java
│       ├── model/Shipment.java
│       ├── dto/ShipmentRequest.java, ShipmentResponse.java
│       ├── repository/ShipmentRepository.java
│       ├── service/ShipmentService.java
│       ├── controller/ShipmentController.java
│       └── event/OrderCreatedEvent.java, OrderEventConsumer.java,
│              ShipmentStatusUpdatedEvent.java, ShipmentEventProducer.java
│
├── notification-service/            ← Notifications (Port 8083)
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/learning/notificationservice/
│       ├── NotificationServiceApplication.java
│       ├── model/Notification.java
│       ├── dto/NotificationResponse.java
│       ├── repository/NotificationRepository.java
│       ├── service/NotificationService.java
│       ├── controller/NotificationController.java
│       └── event/OrderCreatedEvent.java, OrderEventConsumer.java,
│              ShipmentStatusUpdatedEvent.java, ShipmentEventConsumer.java
│
├── ai-service/                      ← AI & Analytics (Port 8084)
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/learning/aiservice/
│       ├── AiServiceApplication.java
│       ├── client/OrderClient.java, ShipmentClient.java
│       ├── dto/OrderResponse.java, ShipmentResponse.java,
│       │    DeliveryPredictionResponse.java, AnomalyResponse.java,
│       │    ChatRequest.java, ChatResponse.java, DashboardStatsResponse.java
│       ├── service/DeliveryPredictionService.java,
│       │    AnomalyDetectionService.java, ChatService.java, DashboardService.java
│       └── controller/AiController.java
│
├── rating-service/                  ← Ratings & Feedback (Port 8085)
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/learning/ratingservice/
│       ├── RatingServiceApplication.java
│       ├── model/Rating.java
│       ├── dto/RatingRequest.java, RatingResponse.java, RatingStatsResponse.java
│       ├── repository/RatingRepository.java
│       ├── service/RatingService.java
│       ├── controller/RatingController.java
│       └── event/ShipmentStatusUpdatedEvent.java, ShipmentEventConsumer.java
│
└── frontend/                        ← React UI (Port 3000)
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── main.jsx
        ├── App.jsx                  ← Routes & Navigation
        ├── App.css                  ← Complete styling
        ├── api.js                   ← All API client functions
        └── pages/
            ├── OrdersPage.jsx       ← Create & list orders
            ├── OrderDetailPage.jsx  ← Order + shipment detail
            ├── ShipmentsPage.jsx    ← Track & update shipments
            ├── NotificationsPage.jsx← View notifications
            ├── RatingsPage.jsx      ← Submit & view ratings
            └── AIDashboardPage.jsx  ← AI Dashboard (4 tabs)
```

---

## Summary

Spring Ship demonstrates a production-ready microservices architecture with:
- **7 backend services** each with a clear responsibility
- **Event-driven communication** via Apache Kafka
- **Fault tolerance** via Resilience4j Circuit Breaker
- **Service discovery** via Netflix Eureka
- **API Gateway** for routing and load balancing
- **AI-powered** delivery prediction and anomaly detection
- **Full-stack** with React frontend
- **Containerized** with Docker Compose

This project covers the most important microservices patterns and is suitable for demonstrating real-world distributed systems knowledge in interviews and portfolio presentations.
