package com.learning.shipmentservice.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ShipmentEventProducer {

    private static final Logger log = LoggerFactory.getLogger(ShipmentEventProducer.class);
    private static final String TOPIC = "shipment-events";

    private final KafkaTemplate<String, ShipmentStatusUpdatedEvent> kafkaTemplate;

    public ShipmentEventProducer(KafkaTemplate<String, ShipmentStatusUpdatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishStatusUpdate(ShipmentStatusUpdatedEvent event) {
        log.info("Publishing shipment status update: shipmentId={}, orderId={}, status={}",
                event.getShipmentId(), event.getOrderId(), event.getStatus());
        kafkaTemplate.send(TOPIC, String.valueOf(event.getOrderId()), event);
    }
}
