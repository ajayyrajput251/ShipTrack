package com.learning.aiservice.service;

import com.learning.aiservice.client.OrderClient;
import com.learning.aiservice.client.ShipmentClient;
import com.learning.aiservice.dto.ChatResponse;
import com.learning.aiservice.dto.OrderResponse;
import com.learning.aiservice.dto.ShipmentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    private final OrderClient orderClient;
    private final ShipmentClient shipmentClient;

    public ChatService(OrderClient orderClient, ShipmentClient shipmentClient) {
        this.orderClient = orderClient;
        this.shipmentClient = shipmentClient;
    }

    public ChatResponse chat(String question) {
        log.info("Processing chat question: {}", question);
        String lowerQuestion = question.toLowerCase();

        // Check if the question contains a number (treat as orderId)
        Pattern pattern = Pattern.compile("\\d+");
        Matcher matcher = pattern.matcher(question);
        if (matcher.find()) {
            Long orderId = Long.parseLong(matcher.group());
            try {
                OrderResponse order = orderClient.getOrderById(orderId);
                String answer = "Order #" + order.getId() + ": " + order.getItemName()
                        + ", Status: " + order.getStatus()
                        + ", Address: " + order.getShippingAddress();
                log.info("Found order {}: {}", orderId, answer);
                return new ChatResponse(answer, orderId);
            } catch (Exception e) {
                log.warn("Order {} not found: {}", orderId, e.getMessage());
                return new ChatResponse("Order #" + orderId + " not found.", orderId);
            }
        }

        // Check for "how many" or "total"
        if (lowerQuestion.contains("how many") || lowerQuestion.contains("total")) {
            List<OrderResponse> orders = orderClient.getAllOrders();
            String answer = "There are " + orders.size() + " total orders in the system";
            log.info(answer);
            return new ChatResponse(answer, null);
        }

        // Check for "delivered"
        if (lowerQuestion.contains("delivered")) {
            List<OrderResponse> orders = orderClient.getAllOrders();
            long deliveredCount = orders.stream()
                    .filter(o -> "DELIVERED".equalsIgnoreCase(o.getStatus()))
                    .count();
            String answer = deliveredCount + " orders have been delivered";
            log.info(answer);
            return new ChatResponse(answer, null);
        }

        // Check for "pending" or "stuck"
        if (lowerQuestion.contains("pending") || lowerQuestion.contains("stuck")) {
            List<ShipmentResponse> shipments = shipmentClient.getAllShipments();
            long pendingCount = shipments.stream()
                    .filter(s -> "PENDING".equalsIgnoreCase(s.getStatus()))
                    .count();
            String answer = pendingCount + " shipments are currently pending";
            log.info(answer);
            return new ChatResponse(answer, null);
        }

        // Check for "status"
        if (lowerQuestion.contains("status")) {
            List<OrderResponse> orders = orderClient.getAllOrders();
            Map<String, Long> statusCounts = orders.stream()
                    .collect(Collectors.groupingBy(
                            o -> o.getStatus().toUpperCase(),
                            Collectors.counting()
                    ));
            String answer = "Orders summary - CREATED: " + statusCounts.getOrDefault("CREATED", 0L)
                    + ", SHIPPED: " + statusCounts.getOrDefault("SHIPPED", 0L)
                    + ", IN_TRANSIT: " + statusCounts.getOrDefault("IN_TRANSIT", 0L)
                    + ", DELIVERED: " + statusCounts.getOrDefault("DELIVERED", 0L);
            log.info(answer);
            return new ChatResponse(answer, null);
        }

        // Default response
        String defaultAnswer = "I can help you track orders! Try asking: " +
                "'Where is order 1?', 'How many orders?', 'Show delivered orders', 'What is the status summary?'";
        log.info("No matching intent, returning default response");
        return new ChatResponse(defaultAnswer, null);
    }
}
