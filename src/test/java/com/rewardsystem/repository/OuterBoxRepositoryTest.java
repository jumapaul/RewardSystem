package com.rewardsystem.repository;

import com.rewardsystem.AbstractTestContainer;
import com.rewardsystem.entity.RewardOuterBoxEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Testcontainers
class OuterBoxRepositoryTest extends AbstractTestContainer {

    @Autowired
    OuterBoxRepository outerBoxRepository;

    @BeforeEach
    void setUp() {
        RewardOuterBoxEntity outerBox = new RewardOuterBoxEntity(
                1, 1, 100, LocalDateTime.now().toString());
        outerBoxRepository.save(outerBox);
        RewardOuterBoxEntity order2 = new RewardOuterBoxEntity(
                2, 1, 100, LocalDateTime.now().toString());
        outerBoxRepository.save(order2);
    }

    @AfterEach
    void tearDown() {
        outerBoxRepository.deleteAll();
    }

    @Test
    void shouldDeleteOrderFromOuterBox() {
        RewardOuterBoxEntity outerBox = new RewardOuterBoxEntity(
                1, 1, 100, LocalDateTime.now().toString());
        RewardOuterBoxEntity outerBoxEntity = outerBoxRepository.save(outerBox);

        outerBoxRepository.delete(outerBoxEntity);

        boolean exists = outerBoxRepository.findById(outerBoxEntity.getId()).isPresent();

        assertFalse(exists);
    }

    @Test
    void shouldReturnAllOrderInOuterBox() {

        List<RewardOuterBoxEntity> allOuterBoxOrders = outerBoxRepository.findAll();

        assertEquals(2, allOuterBoxOrders.size());
    }
}