package com.learning.orderservice.service;

import com.learning.orderservice.client.ShipmentClient;
import com.learning.orderservice.dto.OrderRequest;
import com.learning.orderservice.dto.OrderResponse;
import com.learning.orderservice.dto.ShipmentResponse;
import com.learning.orderservice.event.OrderCreatedEvent;
import com.learning.orderservice.event.OrderEventProducer;
import com.learning.orderservice.model.Order;
import com.learning.orderservice.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;
    private final ShipmentClient shipmentClient;

    public OrderService(OrderRepository orderRepository, OrderEventProducer orderEventProducer,
                        ShipmentClient shipmentClient) {
        this.orderRepository = orderRepository;
        this.orderEventProducer = orderEventProducer;
        this.shipmentClient = shipmentClient;
    }

    public OrderResponse createOrder(OrderRequest request) {
        Order order = new Order(request.getItemName(), request.getQuantity(), request.getShippingAddress());
        order = orderRepository.save(order);

        orderEventProducer.publishOrderCreated(
                new OrderCreatedEvent(order.getId(), order.getItemName(),
                        order.getQuantity(), order.getShippingAddress()));

        return toResponse(order);
    }

    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));

        OrderResponse response = toResponse(order);

        ShipmentResponse shipment = shipmentClient.getShipmentByOrderId(id);
        response.setShipment(shipment);

        return response;
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getItemName(),
                order.getQuantity(),
                order.getShippingAddress(),
                order.getStatus().name(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
