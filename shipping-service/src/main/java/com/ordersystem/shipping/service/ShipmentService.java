package com.ordersystem.shipping.service;

import com.ordersystem.shipping.model.Shipment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ShipmentService {

    private static final Logger log = LoggerFactory.getLogger(ShipmentService.class);

    private final Map<Long, Shipment> shipments = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(5001);

    public Shipment createShipment(Shipment request) {
        log.info("Received shipping request for order {}", request.getOrderId());

        Long id = idGenerator.getAndIncrement();
        Shipment shipment = new Shipment(
                id,
                request.getOrderId(),
                request.getShippingAddress(),
                "CREATED",
                LocalDateTime.now().withNano(0)
        );
        shipments.put(id, shipment);

        log.info("Shipment {} created", id);
        return shipment;
    }

    public List<Shipment> getAllShipments() {
        return new ArrayList<>(shipments.values());
    }

    public Optional<Shipment> getShipmentById(Long id) {
        return Optional.ofNullable(shipments.get(id));
    }

    public Optional<Shipment> updateShipment(Long id, Shipment updated) {
        Shipment existing = shipments.get(id);
        if (existing == null) {
            return Optional.empty();
        }
        if (updated.getOrderId() != null) {
            existing.setOrderId(updated.getOrderId());
        }
        if (updated.getShippingAddress() != null) {
            existing.setShippingAddress(updated.getShippingAddress());
        }
        if (updated.getStatus() != null) {
            existing.setStatus(updated.getStatus());
        }
        shipments.put(id, existing);
        log.info("Shipment {} updated", id);
        return Optional.of(existing);
    }

    public boolean deleteShipment(Long id) {
        Shipment removed = shipments.remove(id);
        if (removed != null) {
            log.info("Shipment {} deleted", id);
            return true;
        }
        return false;
    }
}
