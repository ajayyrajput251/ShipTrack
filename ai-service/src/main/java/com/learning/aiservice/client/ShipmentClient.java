package com.learning.aiservice.client;

import com.learning.aiservice.dto.ShipmentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "shipment-service")
public interface ShipmentClient {

    @GetMapping("/api/shipments")
    List<ShipmentResponse> getAllShipments();
}
