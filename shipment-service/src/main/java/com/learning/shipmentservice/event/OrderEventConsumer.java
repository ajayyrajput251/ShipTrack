package com.learning.shipmentservice.event;

import com.learning.shipmentservice.model.Shipment;
import com.learning.shipmentservice.repository.ShipmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final ShipmentRepository shipmentRepository;

    public OrderEventConsumer(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    @KafkaListener(topics = "order-events", groupId = "shipment-service-group")
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent: orderId={}, item={}", event.getOrderId(), event.getItemName());

        if (shipmentRepository.findByOrderId(event.getOrderId()).isPresent()) {
            log.warn("Shipment already exists for orderId={}", event.getOrderId());
            return;
        }

        Shipment shipment = new Shipment(event.getOrderId(), event.getShippingAddress());
        shipmentRepository.save(shipment);
        log.info("Created shipment for orderId={}", event.getOrderId());
    }
}
