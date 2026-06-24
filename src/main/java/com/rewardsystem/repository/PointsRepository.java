package com.rewardsystem.repository;

import com.rewardsystem.entity.Points;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PointsRepository extends JpaRepository<Points, Integer> {
    Optional<Points> findByUserId(Integer userId);
}
