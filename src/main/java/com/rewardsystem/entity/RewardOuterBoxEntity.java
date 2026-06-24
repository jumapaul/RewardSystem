package com.rewardsystem.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class RewardOuterBoxEntity {
    @Id
    Integer id;
    Integer userId;
    double totalPoints;
    String createdAt;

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

    public RewardOuterBoxEntity() {
    }

    public RewardOuterBoxEntity(Integer id, Integer userId, double totalPoints, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.totalPoints = totalPoints;
        this.createdAt = createdAt;
    }
}
