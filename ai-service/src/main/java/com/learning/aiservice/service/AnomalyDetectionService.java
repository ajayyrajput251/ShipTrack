package com.learning.aiservice.service;

import com.learning.aiservice.client.ShipmentClient;
import com.learning.aiservice.dto.AnomalyResponse;
import com.learning.aiservice.dto.ShipmentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Service
public class AnomalyDetectionService {

    private static final Logger log = LoggerFactory.getLogger(AnomalyDetectionService.class);

    private final ShipmentClient shipmentClient;

    public AnomalyDetectionService(ShipmentClient shipmentClient) {
        this.shipmentClient = shipmentClient;
    }

    public List<AnomalyResponse> detectAnomalies() {
        log.info("Detecting anomalies in shipments");
        List<ShipmentResponse> shipments = shipmentClient.getAllShipments();

        List<AnomalyResponse> anomalies = shipments.stream()
                .filter(shipment -> !"DELIVERED".equalsIgnoreCase(shipment.getStatus()))
                .map(this::analyzeShipment)
                .filter(anomaly -> anomaly != null)
                .sorted(Comparator.comparingLong(AnomalyResponse::getStuckDays).reversed())
                .toList();

        log.info("Detected {} anomalies", anomalies.size());
        return anomalies;
    }

    private AnomalyResponse analyzeShipment(ShipmentResponse shipment) {
        long stuckDays = ChronoUnit.DAYS.between(shipment.getCreatedAt(), LocalDateTime.now());

        if (stuckDays <= 1) {
            return null;
        }

        String severity;
        String message;

        if (stuckDays > 7) {
            severity = "HIGH";
            message = "ALERT: Shipment #" + shipment.getId() + " for order #" + shipment.getOrderId()
                    + " stuck in " + shipment.getStatus() + " for " + stuckDays + " days";
        } else if (stuckDays > 3) {
            severity = "MEDIUM";
            message = "WARNING: Shipment #" + shipment.getId() + " for order #" + shipment.getOrderId()
                    + " in " + shipment.getStatus() + " for " + stuckDays + " days";
        } else {
            severity = "LOW";
            message = "Monitor: Shipment #" + shipment.getId() + " in " + shipment.getStatus()
                    + " for " + stuckDays + " days";
        }

        log.info("Anomaly detected: {}", message);
        return new AnomalyResponse(
                shipment.getOrderId(),
                shipment.getId(),
                shipment.getStatus(),
                stuckDays,
                severity,
                message
        );
    }
}
