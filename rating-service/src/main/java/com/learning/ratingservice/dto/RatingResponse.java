package com.learning.ratingservice.dto;

import java.time.LocalDateTime;

public class RatingResponse {
    private Long id;
    private Long orderId;
    private int stars;
    private String comment;
    private LocalDateTime createdAt;

    public RatingResponse() {}

    public RatingResponse(Long id, Long orderId, int stars, String comment, LocalDateTime createdAt) {
        this.id = id;
        this.orderId = orderId;
        this.stars = stars;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = stars; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
