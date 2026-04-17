package com.learning.ratingservice.dto;

public class RatingRequest {
    private Long orderId;
    private int stars;
    private String comment;

    public RatingRequest() {}

    public RatingRequest(Long orderId, int stars, String comment) {
        this.orderId = orderId;
        this.stars = stars;
        this.comment = comment;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = stars; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
