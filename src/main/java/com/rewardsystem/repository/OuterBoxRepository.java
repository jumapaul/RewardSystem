package com.rewardsystem.repository;

import com.rewardsystem.entity.RewardOuterBoxEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OuterBoxRepository extends JpaRepository<RewardOuterBoxEntity, Integer> {
}
