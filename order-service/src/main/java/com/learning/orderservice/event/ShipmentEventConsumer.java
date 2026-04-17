package com.learning.orderservice.event;

import com.learning.orderservice.model.Order;
import com.learning.orderservice.model.Order.OrderStatus;
import com.learning.orderservice.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ShipmentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(ShipmentEventConsumer.class);

    private final OrderRepository orderRepository;

    public ShipmentEventConsumer(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @KafkaListener(topics = "shipment-events", groupId = "order-service-group")
    public void handleShipmentStatusUpdated(ShipmentStatusUpdatedEvent event) {
        log.info("Received ShipmentStatusUpdatedEvent: orderId={}, status={}", event.getOrderId(), event.getStatus());

        orderRepository.findById(event.getOrderId()).ifPresent(order -> {
            order.setStatus(OrderStatus.valueOf(event.getStatus()));
            orderRepository.save(order);
            log.info("Updated order {} status to {}", order.getId(), event.getStatus());
        });
    }
}
