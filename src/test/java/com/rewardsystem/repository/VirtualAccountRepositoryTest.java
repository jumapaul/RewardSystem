package com.rewardsystem.repository;

import com.rewardsystem.AbstractTestContainer;
import com.rewardsystem.entity.VirtualAccount;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Testcontainers
class VirtualAccountRepositoryTest extends AbstractTestContainer {

    @Autowired
    VirtualAccountRepository repository;

    @BeforeEach
    void setUp() {
        VirtualAccount virtualAccount = new VirtualAccount(
                1, BigDecimal.valueOf(100)
        );

        repository.save(virtualAccount);
    }

    @AfterEach
    void tearDown() {
        repository.deleteAll();
    }

    @Test
    void shouldReturnUserVirtualAccountIfExists() {

        //when
        boolean exists = repository.findByUserId(1).isPresent();
        //then
        assertTrue(exists);
    }

    @Test
    void shouldNotReturnUserVirtualAccountIfDoesNotExist() {
        //when
        boolean exists = repository.findByUserId(2).isPresent();
        //then
        assertFalse(exists);
    }
}