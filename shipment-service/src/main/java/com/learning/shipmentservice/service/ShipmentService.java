package com.learning.shipmentservice.service;

import com.learning.shipmentservice.dto.ShipmentResponse;
import com.learning.shipmentservice.event.ShipmentEventProducer;
import com.learning.shipmentservice.event.ShipmentStatusUpdatedEvent;
import com.learning.shipmentservice.model.Shipment;
import com.learning.shipmentservice.model.Shipment.ShipmentStatus;
import com.learning.shipmentservice.repository.ShipmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final ShipmentEventProducer shipmentEventProducer;

    public ShipmentService(ShipmentRepository shipmentRepository, ShipmentEventProducer shipmentEventProducer) {
        this.shipmentRepository = shipmentRepository;
        this.shipmentEventProducer = shipmentEventProducer;
    }

    public List<ShipmentResponse> getAllShipments() {
        return shipmentRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public ShipmentResponse getShipmentById(Long id) {
        Shipment shipment = shipmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Shipment not found with id: " + id));
        return toResponse(shipment);
    }

    public ShipmentResponse getShipmentByOrderId(Long orderId) {
        Shipment shipment = shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Shipment not found for orderId: " + orderId));
        return toResponse(shipment);
    }

    public ShipmentResponse updateStatus(Long id, String status) {
        Shipment shipment = shipmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Shipment not found with id: " + id));

        ShipmentStatus newStatus = ShipmentStatus.valueOf(status.toUpperCase());
        shipment.setStatus(newStatus);
        shipmentRepository.save(shipment);

        shipmentEventProducer.publishStatusUpdate(
                new ShipmentStatusUpdatedEvent(shipment.getId(), shipment.getOrderId(), newStatus.name()));

        return toResponse(shipment);
    }

    private ShipmentResponse toResponse(Shipment shipment) {
        return new ShipmentResponse(
                shipment.getId(),
                shipment.getOrderId(),
                shipment.getShippingAddress(),
                shipment.getStatus().name(),
                shipment.getCreatedAt(),
                shipment.getUpdatedAt()
        );
    }
}
