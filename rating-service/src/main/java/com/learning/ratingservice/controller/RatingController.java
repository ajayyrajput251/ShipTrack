package com.learning.ratingservice.controller;

import com.learning.ratingservice.dto.RatingRequest;
import com.learning.ratingservice.dto.RatingResponse;
import com.learning.ratingservice.dto.RatingStatsResponse;
import com.learning.ratingservice.service.RatingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping
    public ResponseEntity<RatingResponse> submitRating(@RequestBody RatingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ratingService.submitRating(request));
    }

    @GetMapping
    public ResponseEntity<List<RatingResponse>> getAllRatings() {
        return ResponseEntity.ok(ratingService.getAllRatings());
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<RatingResponse> getRatingByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.ok(ratingService.getRatingByOrderId(orderId));
    }

    @GetMapping("/stats")
    public ResponseEntity<RatingStatsResponse> getRatingStats() {
        return ResponseEntity.ok(ratingService.getRatingStats());
    }
}
