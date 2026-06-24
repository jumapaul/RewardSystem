package com.rewardsystem.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.time.LocalDateTime;

@Entity
@EntityListeners(AuditingEntityListener.class)
public class Points {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private Integer userId;
    private double totalPoints;
    private String createdAt;
    @LastModifiedDate
    private LocalDateTime updatedAt;

    public Points() {
    }

    public Points(Integer userId, double totalPoints, String createdAt) {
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

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public void setTotalPoints(double totalPoints) {
        this.totalPoints = totalPoints;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
