# Order Service

Creates orders and coordinates asynchronous (Kafka) and synchronous (HTTP `RestTemplate`) communication.

- **Port**: `8082`
- **REST APIs**: `POST /api/orders`, `GET /api/orders`, `GET /api/orders/{id}`
- **Kafka Producer**: `order-events` (`ORDER_CREATED`)
- **Kafka Consumer**: `inventory-events` (`INVENTORY_RESERVED`)
- **HTTP Client**: `RestTemplate` calling `shipping.service.base-url`

## Run Locally
```bash
SHIPPING_SERVICE_BASE_URL=http://18.188.125.181:8083 mvn spring-boot:run
```
