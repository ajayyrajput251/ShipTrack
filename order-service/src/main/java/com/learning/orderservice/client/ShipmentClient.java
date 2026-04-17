package com.learning.orderservice.client;

import com.learning.orderservice.dto.ShipmentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "shipment-service", fallback = ShipmentClientFallback.class)
public interface ShipmentClient {

    @GetMapping("/api/shipments/order/{orderId}")
    ShipmentResponse getShipmentByOrderId(@PathVariable("orderId") Long orderId);
}
