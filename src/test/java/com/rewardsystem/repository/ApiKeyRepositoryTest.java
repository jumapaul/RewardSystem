package com.rewardsystem.repository;

import com.rewardsystem.AbstractTestContainer;
import com.rewardsystem.entity.ApiKey;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;


@DataJpaTest
@Testcontainers
class ApiKeyRepositoryTest extends AbstractTestContainer {

    @Autowired
    ApiKeyRepository underTest;

    @BeforeEach
    void setUp() {
        ApiKey apiKey = new ApiKey(
                "CftomUwLVZCEUWCwsH2KPW0uFahtsIbICYn2XvQAtVE",
                "admin",
                LocalDateTime.now().plusMonths(6),
                1
        );

        ApiKey inactiveKey = new ApiKey(
                "CftomUwLVZCEUWCwsH2KPW0uFahtsIbICYn2XvQA",
                "admin",
                LocalDateTime.now().plusMonths(6),
                1
        );

        ApiKey savedActive = underTest.save(inactiveKey);

        underTest.save(apiKey);
        //Update the active
        savedActive.setActive(false);
        underTest.save(savedActive);
    }

    @AfterEach
    void tearDown() {
        underTest.deleteAll();
    }

    @Test
    void shouldReturnTheKeyWhenKeyHashExists() {
        //when
        Optional<ApiKey> apiKey = underTest.findByKeyHash("CftomUwLVZCEUWCwsH2KPW0uFahtsIbICYn2XvQAtVE");

        //then
        assertTrue(apiKey.isPresent());
    }

    @Test
    void shouldNotReturnApiKeyWhenKeyHashDoesNotExist() {
        Optional<ApiKey> apiKey = underTest.findByKeyHash("CftomUwLVZCEUWCwsH2KPW0uFahtsIbICYn2XvQAtV");

        assertFalse(apiKey.isPresent());
    }

    @Test
    void shouldReturnApiKeyWhenActive() {
        Optional<ApiKey> apiKey = underTest.findByKeyHashAndIsActiveTrue("CftomUwLVZCEUWCwsH2KPW0uFahtsIbICYn2XvQAtV");

        assertFalse(apiKey.isPresent());
    }

    @Test
    void shouldNotReturnApiKeWhenIsInactive() {
        Optional<ApiKey> apiKey = underTest.findByKeyHashAndIsActiveTrue("CftomUwLVZCEUWCwsH2KPW0uFahtsIbICYn2XvQA");
        assertFalse(apiKey.isPresent());
    }

    @Test
    void shouldNotReturnKeyWhenKeyHashDoesNotExistAndFilteringByActive(){
        //when
        Optional<ApiKey> apiKey = underTest.findByKeyHash("CftomUwLVZCEUWCwsH2KPW0uFahtsIbICYn2XvQ");

        //then
        assertFalse(apiKey.isPresent());
    }
}