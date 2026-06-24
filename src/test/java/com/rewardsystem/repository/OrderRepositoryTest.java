package com.rewardsystem.repository;

import com.rewardsystem.AbstractTestContainer;
import com.rewardsystem.entity.Orders;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@Testcontainers
class OrderRepositoryTest extends AbstractTestContainer {

    @Autowired
    OrderRepository orderRepository;


    @Test
    void shouldSaveOrderToDatabase() {
        Orders orders = new Orders(1, 3, BigDecimal.valueOf(1000));
        Orders savedOrder = orderRepository.save(orders);

        assertNotNull(savedOrder.getId());
    }

    @AfterEach
    void tearDown() {
        orderRepository.deleteAll();
    }
}