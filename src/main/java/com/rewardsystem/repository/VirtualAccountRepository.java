package com.rewardsystem.repository;

import com.rewardsystem.entity.VirtualAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VirtualAccountRepository extends JpaRepository<VirtualAccount, Integer> {
    Optional<VirtualAccount> findByUserId(Integer userId);
}
