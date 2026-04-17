package com.learning.aiservice.client;

import com.learning.aiservice.dto.OrderResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "order-service")
public interface OrderClient {

    @GetMapping("/api/orders")
    List<OrderResponse> getAllOrders();

    @GetMapping("/api/orders/{id}")
    OrderResponse getOrderById(@PathVariable("id") Long id);
}
