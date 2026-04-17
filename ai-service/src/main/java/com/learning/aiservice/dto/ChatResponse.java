package com.learning.aiservice.dto;

public class ChatResponse {
    private String answer;
    private Long relatedOrderId;

    public ChatResponse() {}

    public ChatResponse(String answer, Long relatedOrderId) {
        this.answer = answer;
        this.relatedOrderId = relatedOrderId;
    }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public Long getRelatedOrderId() { return relatedOrderId; }
    public void setRelatedOrderId(Long relatedOrderId) { this.relatedOrderId = relatedOrderId; }
}
