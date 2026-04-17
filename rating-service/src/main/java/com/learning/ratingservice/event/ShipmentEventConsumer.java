package com.learning.ratingservice.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ShipmentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(ShipmentEventConsumer.class);

    @KafkaListener(topics = "shipment-events", groupId = "rating-service-group")
    public void handleShipmentStatusUpdated(ShipmentStatusUpdatedEvent event) {
        log.info("Received ShipmentStatusUpdatedEvent: orderId={}, status={}", event.getOrderId(), event.getStatus());

        if ("DELIVERED".equals(event.getStatus())) {
            log.info("Order #{} delivered - eligible for rating", event.getOrderId());
        } else {
            log.info("Order #{} status updated to {}", event.getOrderId(), event.getStatus());
        }
    }
}
