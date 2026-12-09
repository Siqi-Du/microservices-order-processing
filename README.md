# Microservices Order Processing System

A lightweight Minimum Viable Product (MVP) microservices order-processing system built with **Spring Boot**, **Apache Kafka**, **REST (`RestTemplate`)**, and **AWS ECS (Fargate)**.

---

## 1. Project Overview

This project demonstrates both **asynchronous** (Apache Kafka) and **synchronous** (HTTP REST) communication across three independent Spring Boot microservices using thread-safe in-memory storage (`ConcurrentHashMap`):

- **Product Service** (Local) — Manages products and reserves inventory via Kafka events.
- **Order Service** (Local) — Creates orders, coordinates the Kafka workflow, and calls the Shipping Service synchronously over HTTP.
- **Shipping Service** (AWS ECS Fargate) — Creates and manages shipment records.

---

## 2. Architecture Diagram

```mermaid
sequenceDiagram
    actor User as User (Postman / curl)
    participant Order as Order Service (Local :8082)
    participant Kafka as Apache Kafka (Local :9092)
    participant Product as Product Service (Local :8081)
    participant Shipping as Shipping Service (AWS ECS :8083)

    User->>Product: POST /api/products (Create Laptop, qty=10)
    User->>Order: POST /api/orders (productId=1, qty=2)
    Order->>Order: Save Order (status=PENDING)
    Order-->>User: Return PENDING Order
    Order->>Kafka: Publish ORDER_CREATED to order-events (Key=orderId)
    Kafka->>Product: Consume ORDER_CREATED
    Product->>Product: Check & Reduce Inventory (10 -> 8)
    Product->>Kafka: Publish INVENTORY_RESERVED to inventory-events (Key=orderId)
    Kafka->>Order: Consume INVENTORY_RESERVED
    Order->>Order: Update Order status to CONFIRMED
    Order->>Shipping: HTTP POST /api/shipments (RestTemplate)
    Shipping->>Shipping: Create Shipment (status=CREATED)
    Shipping-->>Order: Return ShipmentResponse (shipmentId=5001)
    Order->>Order: Save shipmentId=5001 on Order
```

---

## 3. Description of the Three Services

| Service | Responsibility | Storage | Communication |
| :--- | :--- | :--- | :--- |
| **Product Service** | Product CRUD and atomic inventory reservation | `ConcurrentHashMap<Long, Product>` | REST APIs; Kafka Consumer (`order-events`) & Producer (`inventory-events`) |
| **Order Service** | Order creation and end-to-end workflow coordination | `ConcurrentHashMap<Long, Order>` | REST APIs; Kafka Producer (`order-events`) & Consumer (`inventory-events`); HTTP `RestTemplate` client |
| **Shipping Service** | Shipment CRUD | `ConcurrentHashMap<Long, Shipment>` | REST APIs (deployed on AWS ECS Fargate) |

### Project Structure

```text
OrderSystem/
├── product-service/
│   ├── src/
│   ├── pom.xml
│   └── README.md
├── order-service/
│   ├── src/
│   ├── pom.xml
│   └── README.md
├── shipping-service/
│   ├── src/
│   ├── pom.xml
│   ├── Dockerfile
│   └── README.md
├── postman/
│   └── microservices-homework.postman_collection.json
├── docker-compose.yml
└── README.md
```

---

## 4. Service Ports

| Service | Port | Location |
| :--- | :---: | :--- |
| Product Service | `8081` | Local (`http://localhost:8081`) |
| Order Service | `8082` | Local (`http://localhost:8082`) |
| Shipping Service | `8083` | AWS ECS (`http://18.188.125.181:8083`) |
| Apache Kafka | `9092` | Local (`localhost:9092`) |

---

## 5. Kafka Topic Names

| Topic | Producer | Consumer | Message Format | Key |
| :--- | :--- | :--- | :--- | :--- |
| `order-events` | Order Service | Product Service | JSON (`ORDER_CREATED`) | `orderId` |
| `inventory-events` | Product Service | Order Service | JSON (`INVENTORY_RESERVED`) | `orderId` |

---

## 6. Instructions for Starting Kafka

### Option A: Local Apache Kafka (KRaft mode)
```bash
# From your local Kafka directory (e.g., kafka_2.13-4.4.0)
./bin/kafka-server-start.sh config/server.properties
```

### Option B: Docker / Podman Compose
```bash
docker compose up -d
# or
podman compose up -d
```

---

## 7. Instructions for Running Each Service

Build and run each service with Maven (Java 17+):

```bash
# 1. Product Service (Port 8081)
cd product-service
mvn spring-boot:run

# 2. Order Service (Port 8082) — points to AWS Shipping Service by default
cd order-service
SHIPPING_SERVICE_BASE_URL=http://18.188.125.181:8083 mvn spring-boot:run

# 3. Shipping Service (Port 8083 — optional locally; deployed on AWS ECS)
cd shipping-service
mvn spring-boot:run
```

---

## 8. AWS Shipping Service URL

- **Base URL**: `http://18.188.125.181:8083`
- **Shipments Endpoint**: `http://18.188.125.181:8083/api/shipments`
- **Deployment Platform**: AWS ECS (Fargate), Region `us-east-2`, Cluster `order-system-cluster`, Service `shipping-service`.

---

## 9. Example API Requests

### Create Product
```bash
curl -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop","price":999.99,"quantity":10}'
```

### Create Order
```bash
curl -X POST http://localhost:8082/api/orders \
  -H "Content-Type: application/json" \
  -d '{"productId":1,"quantity":2,"shippingAddress":"123 Main Street, Arlington, VA"}'
```

### Verify Final Order
```bash
curl http://localhost:8082/api/orders/1001
```

### Verify Updated Product Inventory
```bash
curl http://localhost:8081/api/products/1
```

### Verify Shipment on AWS ECS
```bash
curl http://18.188.125.181:8083/api/shipments/5001
```

You can also import `postman/microservices-homework.postman_collection.json` directly into Postman.

---

## 10. Complete Testing Steps

1. Start Apache Kafka on `localhost:9092`.
2. Start **Product Service** (`8081`) and **Order Service** (`8082`, configured with `shipping.service.base-url=http://18.188.125.181:8083`).
3. Confirm **Shipping Service** on AWS ECS is reachable via `GET http://18.188.125.181:8083/api/shipments`.
4. Send `POST http://localhost:8081/api/products` with `quantity: 10`. Confirm `id: 1` is returned.
5. Send `POST http://localhost:8082/api/orders` with `productId: 1`, `quantity: 2`. Confirm initial status is `PENDING`.
6. Wait 1–2 seconds for Kafka event processing, then send `GET http://localhost:8082/api/orders/1001`. Confirm `status: "CONFIRMED"` and `shipmentId: 5001`.
7. Send `GET http://localhost:8081/api/products/1`. Confirm `quantity: 8`.
8. Send `GET http://18.188.125.181:8083/api/shipments/5001`. Confirm the shipment exists on AWS with `status: "CREATED"`.

---

## 11. Execution Logs & Screenshots

### Verified Service Logs

**Order Service:**
```text
Order 1001 created with status PENDING
Published ORDER_CREATED event for order 1001
Received INVENTORY_RESERVED event for order 1001
Order 1001 updated to CONFIRMED
Sending shipping request for order 1001
Shipment 5001 created for order 1001
```

**Product Service:**
```text
Received ORDER_CREATED event for order 1001
Product 1 inventory changed from 10 to 8
Published INVENTORY_RESERVED event for order 1001
```

**Shipping Service (AWS ECS / CloudWatch `/ecs/shipping-service`):**
```text
Received shipping request for order 1001
Shipment 5001 created
```

*(Add demonstration screenshots in `docs/screenshots/` for submission.)*

---

## 12. Assumptions and Known Limitations

- **In-Memory Storage Only**: All three services store data in `ConcurrentHashMap`. Data is cleared when a service restarts (expected for this MVP).
- **Single Product per Order**: Each order contains one `productId` and `quantity`.
- **No Authentication / Database / Payment**: Out of scope per assignment requirements.
- **AWS Public IP**: Because ECS Fargate is configured without an Application Load Balancer, stopping and restarting the ECS task may assign a new public IP. Update `SHIPPING_SERVICE_BASE_URL` if the task is restarted.
