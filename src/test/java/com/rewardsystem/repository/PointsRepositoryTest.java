package com.rewardsystem.repository;

import com.rewardsystem.AbstractTestContainer;
import com.rewardsystem.entity.Points;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@Testcontainers
class PointsRepositoryTest extends AbstractTestContainer {

    @Autowired
    PointsRepository pointsRepository;

    @BeforeEach
    void setUp() {
        Points points = new Points(
                1, 100, LocalDateTime.now().toString()
        );

        pointsRepository.save(points);
    }

    @AfterEach
    void tearDown() {
        pointsRepository.deleteAll();
    }

    @Test
    void shouldReturnUserPointsWhenUserExists() {
        //when
        boolean exists = pointsRepository.findByUserId(1).isPresent();

        //Then
        assertTrue(exists);
    }

    @Test
    void shouldNotReturnUserPointsWhenUserDoesNotExist() {
        boolean exists = pointsRepository.findByUserId(2).isPresent();

        assertFalse(exists);
    }
}