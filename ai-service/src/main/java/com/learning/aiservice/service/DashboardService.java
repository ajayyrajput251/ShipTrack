package com.learning.aiservice.service;

import com.learning.aiservice.client.OrderClient;
import com.learning.aiservice.client.ShipmentClient;
import com.learning.aiservice.dto.DashboardStatsResponse;
import com.learning.aiservice.dto.OrderResponse;
import com.learning.aiservice.dto.ShipmentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardService.class);

    private final OrderClient orderClient;
    private final ShipmentClient shipmentClient;

    public DashboardService(OrderClient orderClient, ShipmentClient shipmentClient) {
        this.orderClient = orderClient;
        this.shipmentClient = shipmentClient;
    }

    public DashboardStatsResponse getDashboardStats() {
        log.info("Generating dashboard stats");

        List<OrderResponse> orders = orderClient.getAllOrders();
        List<ShipmentResponse> shipments = shipmentClient.getAllShipments();

        int totalOrders = orders.size();
        int totalShipments = shipments.size();

        int pendingCount = (int) orders.stream()
                .filter(o -> "CREATED".equalsIgnoreCase(o.getStatus()) || "PENDING".equalsIgnoreCase(o.getStatus()))
                .count();
        int shippedCount = (int) orders.stream()
                .filter(o -> "SHIPPED".equalsIgnoreCase(o.getStatus()))
                .count();
        int inTransitCount = (int) orders.stream()
                .filter(o -> "IN_TRANSIT".equalsIgnoreCase(o.getStatus()))
                .count();
        int deliveredCount = (int) orders.stream()
                .filter(o -> "DELIVERED".equalsIgnoreCase(o.getStatus()))
                .count();

        String averageDeliveryMessage;
        List<OrderResponse> deliveredOrders = orders.stream()
                .filter(o -> "DELIVERED".equalsIgnoreCase(o.getStatus()))
                .filter(o -> o.getCreatedAt() != null && o.getUpdatedAt() != null)
                .toList();

        if (!deliveredOrders.isEmpty()) {
            double avgDays = deliveredOrders.stream()
                    .mapToLong(o -> ChronoUnit.DAYS.between(o.getCreatedAt(), o.getUpdatedAt()))
                    .average()
                    .orElse(0.0);
            averageDeliveryMessage = "Average delivery time: " + Math.round(avgDays) + " days";
        } else {
            averageDeliveryMessage = "No deliveries completed yet";
        }

        log.info("Dashboard stats - Orders: {}, Shipments: {}, Delivered: {}", totalOrders, totalShipments, deliveredCount);

        return new DashboardStatsResponse(
                totalOrders,
                totalShipments,
                pendingCount,
                shippedCount,
                inTransitCount,
                deliveredCount,
                averageDeliveryMessage
        );
    }
}
