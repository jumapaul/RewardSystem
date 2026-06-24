package com.rewardsystem.dto;

public class RewardEvent {
    Integer id;
    Integer userId;
    double totalPoints;
    String createdAt;

    public RewardEvent() {
    }

    public RewardEvent(Integer id, Integer userId, double totalPoints, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.totalPoints = totalPoints;
        this.createdAt = createdAt;
    }

    public Integer getId() {
        return id;
    }

    public Integer getUserId() {
        return userId;
    }

    public double getTotalPoints() {
        return totalPoints;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
