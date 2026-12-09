# Shipping Service

Creates and manages shipment records using `ConcurrentHashMap`. Deployed to **AWS ECS (Fargate)**.

- **Port**: `8083`
- **REST APIs**: `POST/GET/PUT/DELETE /api/shipments`
- **AWS Endpoint**: `http://18.188.125.181:8083/api/shipments`

## Run Locally
```bash
mvn spring-boot:run
```

## Build Container Image
```bash
podman build --platform linux/amd64 -t shipping-service:latest .
```
