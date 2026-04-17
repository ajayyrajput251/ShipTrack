package com.learning.aiservice.controller;

import com.learning.aiservice.dto.*;
import com.learning.aiservice.service.AnomalyDetectionService;
import com.learning.aiservice.service.ChatService;
import com.learning.aiservice.service.DashboardService;
import com.learning.aiservice.service.DeliveryPredictionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final DeliveryPredictionService deliveryPredictionService;
    private final AnomalyDetectionService anomalyDetectionService;
    private final ChatService chatService;
    private final DashboardService dashboardService;

    public AiController(DeliveryPredictionService deliveryPredictionService,
                        AnomalyDetectionService anomalyDetectionService,
                        ChatService chatService,
                        DashboardService dashboardService) {
        this.deliveryPredictionService = deliveryPredictionService;
        this.anomalyDetectionService = anomalyDetectionService;
        this.chatService = chatService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/predict/{orderId}")
    public ResponseEntity<DeliveryPredictionResponse> predictDelivery(@PathVariable Long orderId) {
        return ResponseEntity.ok(deliveryPredictionService.predictDelivery(orderId));
    }

    @GetMapping("/predict")
    public ResponseEntity<List<DeliveryPredictionResponse>> predictAll() {
        return ResponseEntity.ok(deliveryPredictionService.predictAll());
    }

    @GetMapping("/anomalies")
    public ResponseEntity<List<AnomalyResponse>> detectAnomalies() {
        return ResponseEntity.ok(anomalyDetectionService.detectAnomalies());
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        return ResponseEntity.ok(chatService.chat(request.getQuestion()));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStatsResponse> getDashboardStats() {
        return ResponseEntity.ok(dashboardService.getDashboardStats());
    }
}
