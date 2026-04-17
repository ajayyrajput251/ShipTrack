package com.learning.notificationservice.event;

import com.learning.notificationservice.model.Notification;
import com.learning.notificationservice.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final NotificationService notificationService;

    public OrderEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "order-events", groupId = "notification-service-group")
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent: orderId={}, item={}", event.getOrderId(), event.getItemName());

        String message = String.format(
                "Your order #%d for %s (qty: %d) has been placed successfully! Shipping to: %s",
                event.getOrderId(), event.getItemName(), event.getQuantity(), event.getShippingAddress());

        notificationService.createNotification(event.getOrderId(), message, Notification.NotificationType.ORDER_CREATED);
    }
}
