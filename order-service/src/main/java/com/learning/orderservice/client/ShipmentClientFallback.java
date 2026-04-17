package com.learning.orderservice.client;

import com.learning.orderservice.dto.ShipmentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ShipmentClientFallback implements ShipmentClient {

    private static final Logger log = LoggerFactory.getLogger(ShipmentClientFallback.class);

    @Override
    public ShipmentResponse getShipmentByOrderId(Long orderId) {
        log.warn("Circuit breaker fallback: shipment-service unavailable for orderId={}", orderId);
        ShipmentResponse fallback = new ShipmentResponse();
        fallback.setOrderId(orderId);
        fallback.setStatus("UNAVAILABLE");
        fallback.setShippingAddress("Shipment service temporarily unavailable");
        return fallback;
    }
}
