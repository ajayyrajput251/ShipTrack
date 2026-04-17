package com.learning.aiservice.service;

import com.learning.aiservice.client.OrderClient;
import com.learning.aiservice.dto.DeliveryPredictionResponse;
import com.learning.aiservice.dto.OrderResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeliveryPredictionService {

    private static final Logger log = LoggerFactory.getLogger(DeliveryPredictionService.class);

    private final OrderClient orderClient;

    public DeliveryPredictionService(OrderClient orderClient) {
        this.orderClient = orderClient;
    }

    public DeliveryPredictionResponse predictDelivery(Long orderId) {
        log.info("Predicting delivery for order: {}", orderId);
        OrderResponse order = orderClient.getOrderById(orderId);

        String address = order.getShippingAddress().toLowerCase();
        int estimatedDays;
        String confidence;

        if (address.contains("metro") || address.contains("mumbai") || address.contains("delhi")
                || address.contains("bangalore") || address.contains("new york") || address.contains("london")) {
            estimatedDays = 2;
            confidence = "HIGH";
        } else if (address.contains("rural") || order.getShippingAddress().length() > 50) {
            estimatedDays = 6;
            confidence = "LOW";
        } else {
            estimatedDays = 4;
            confidence = "MEDIUM";
        }

        String message = "Estimated delivery in " + estimatedDays + " days to " + order.getShippingAddress();
        log.info("Prediction for order {}: {} days, confidence: {}", orderId, estimatedDays, confidence);

        return new DeliveryPredictionResponse(
                order.getId(),
                order.getItemName(),
                order.getShippingAddress(),
                estimatedDays,
                confidence,
                message
        );
    }

    public List<DeliveryPredictionResponse> predictAll() {
        log.info("Predicting delivery for all non-delivered orders");
        List<OrderResponse> orders = orderClient.getAllOrders();

        return orders.stream()
                .filter(order -> !"DELIVERED".equalsIgnoreCase(order.getStatus()))
                .map(order -> predictDelivery(order.getId()))
                .toList();
    }
}
