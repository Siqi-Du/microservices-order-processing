# Product Service

Manages products and available inventory using `ConcurrentHashMap`.

- **Port**: `8081`
- **REST APIs**: `POST/GET/PUT/DELETE /api/products`
- **Kafka Consumer**: `order-events` (`ORDER_CREATED`)
- **Kafka Producer**: `inventory-events` (`INVENTORY_RESERVED`)

## Run Locally
```bash
mvn spring-boot:run
```
