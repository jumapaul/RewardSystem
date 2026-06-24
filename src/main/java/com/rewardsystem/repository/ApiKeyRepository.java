package com.rewardsystem.repository;

import com.rewardsystem.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {

    Optional<ApiKey> findByKeyHash(String keyHash);

    Optional<ApiKey> findByKeyHashAndIsActiveTrue(String keyHash);

    Optional<ApiKey> findByUserIdAndIsActiveTrue(Integer userId);

    void deleteByKeyHash(String hash);
}
