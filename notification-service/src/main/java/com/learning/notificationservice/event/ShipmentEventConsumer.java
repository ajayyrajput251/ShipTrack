package com.learning.notificationservice.event;

import com.learning.notificationservice.model.Notification;
import com.learning.notificationservice.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ShipmentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(ShipmentEventConsumer.class);

    private final NotificationService notificationService;

    public ShipmentEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "shipment-events", groupId = "notification-service-group")
    public void handleShipmentStatusUpdated(ShipmentStatusUpdatedEvent event) {
        log.info("Received ShipmentStatusUpdatedEvent: orderId={}, status={}", event.getOrderId(), event.getStatus());

        switch (event.getStatus()) {
            case "SHIPPED" -> {
                String message = String.format("Great news! Your order #%d has been shipped!", event.getOrderId());
                notificationService.createNotification(event.getOrderId(), message, Notification.NotificationType.ORDER_SHIPPED);
            }
            case "IN_TRANSIT" -> {
                String message = String.format("Your order #%d is on the way!", event.getOrderId());
                notificationService.createNotification(event.getOrderId(), message, Notification.NotificationType.ORDER_IN_TRANSIT);
            }
            case "DELIVERED" -> {
                String message = String.format("Your order #%d has been delivered successfully!", event.getOrderId());
                notificationService.createNotification(event.getOrderId(), message, Notification.NotificationType.ORDER_DELIVERED);
            }
            default -> log.info("Unhandled shipment status: {} for orderId={}", event.getStatus(), event.getOrderId());
        }
    }
}
