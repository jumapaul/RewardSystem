package com.rewardsystem.service;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.rewardsystem.AbstractTestContainer;
import com.rewardsystem.dto.ApiKeyResponse;
import com.rewardsystem.dto.ApiRequestDto;
import com.rewardsystem.entity.ApiKey;
import com.rewardsystem.mappers.ApiKeyMappers;
import com.rewardsystem.repository.ApiKeyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiKeyServiceTest extends AbstractTestContainer {

    @InjectMocks
    ApiKeyService apiKeyService;

    @Mock
    ApiKeyMappers apiKeyMappers;

    @Mock
    ApiKeyRepository apiKeyRepository;

    CacheManager cacheManager;
    Cache cache;

    private ApiKey apiKey;
    private String hashedKey;
    private Integer userId;

    @BeforeEach
    void setUp() {
        hashedKey = "hashedKey";
        userId = 1;
        apiKey = new ApiKey(
                hashedKey,
                "admin",
                LocalDateTime.now().plusMonths(6),
                userId
        );

        CaffeineCacheManager caffeineCacheManager = new CaffeineCacheManager();
        caffeineCacheManager.setCacheNames(List.of("apiKeys"));
        caffeineCacheManager.setCaffeine(Caffeine.newBuilder().expireAfterWrite(10, TimeUnit.MINUTES));
        cacheManager = caffeineCacheManager;
        cache = cacheManager.getCache("apiKeys");
        apiKeyService = new ApiKeyService(apiKeyRepository, apiKeyMappers, cacheManager);
    }

    @Test
    void shouldCreateApiKeyAndReturnResponse() {
        //Given
        ApiRequestDto requestDto = new ApiRequestDto("admin", userId);

        ApiKeyResponse expectedResponse = new ApiKeyResponse(
                hashedKey,
                true,
                "admin",
                LocalDateTime.now(),
                LocalDateTime.now().plusMonths(6),
                LocalDateTime.now(),
                userId
        );
        //When
        when(apiKeyMappers.toApiKey(anyString(), eq(requestDto))).thenReturn(apiKey);
        when(apiKeyRepository.save(any(ApiKey.class))).thenReturn(apiKey);
        when(apiKeyMappers.toApiKeyResponse(apiKey)).thenReturn(expectedResponse);

        ApiKeyResponse response = apiKeyService.createApiKey(requestDto);
        //Then
        assertNotNull(response);
        assertEquals(1, response.userId());
    }

    @Test
    void shouldRevokeOldKeysBeforeCreatingNewOne() {
        //Given
        ApiRequestDto requestDto = new ApiRequestDto("admin", 1);

        ApiKeyResponse expectedResponse = new ApiKeyResponse(
                hashedKey,
                true,
                "admin",
                LocalDateTime.now(),
                LocalDateTime.now().plusMonths(6),
                LocalDateTime.now(),
                userId
        );
        //when
        when(apiKeyMappers.toApiKey(anyString(), eq(requestDto))).thenReturn(apiKey);
        when(apiKeyRepository.save(any(ApiKey.class))).thenReturn(apiKey);
        when(apiKeyMappers.toApiKeyResponse(apiKey)).thenReturn(expectedResponse);
        apiKeyService.createApiKey(requestDto);

        //then
        verify(apiKeyRepository, times(1)).findByUserIdAndIsActiveTrue(requestDto.userId());

    }

    @Test
    void shouldRevokeOldKeys() {
        when(apiKeyRepository.findByUserIdAndIsActiveTrue(userId)).thenReturn(Optional.of(apiKey));
        when(apiKeyRepository.save(any(ApiKey.class))).thenReturn(apiKey);
        apiKeyService.revokeOldKeys(userId);
        //then
        assertFalse(apiKey.getActive());
    }

    @Test
    void shouldEvictOldKeysFromCache() {
        when(apiKeyRepository.findByUserIdAndIsActiveTrue(userId)).thenReturn(Optional.of(apiKey));
        when(apiKeyRepository.save(any(ApiKey.class))).thenReturn(apiKey);
        apiKeyService.revokeOldKeys(userId);

        assertNull(cache.get(apiKey.getKeyHash()));
    }

    @Test
    void shouldNotEvictWhenNoActiveKeyExist() {
        when(apiKeyRepository.findByUserIdAndIsActiveTrue(userId)).thenReturn(Optional.empty());


        apiKeyService.revokeOldKeys(userId);

        //then
        verify(apiKeyRepository, never()).save(any());  //Nothing saved
        assertNull(cache.get(apiKey.getKeyHash())); // Cache never touched
    }

    @Test
    void shouldReturnApiKeyWhenHashExists() {

        when(apiKeyRepository.findByKeyHashAndIsActiveTrue(hashedKey)).thenReturn(Optional.of(apiKey));
        ApiKey result = apiKeyService.findActiveByHash(hashedKey);

        assertNotNull(result);
    }

    @Test
    void shouldReturnNullIfTheActiveKeyDoesNotExist() {
        when(apiKeyRepository.findByKeyHashAndIsActiveTrue("nonExistenceKey")).thenReturn(Optional.empty());
        ApiKey result = apiKeyService.findActiveByHash("nonExistenceKey");

        assertNull(result);
    }

    @Test
    void shouldDeleteTheKeyIfExists() {
        apiKeyService.deleteKeyByHash(hashedKey);

        verify(apiKeyRepository).deleteByKeyHash(hashedKey);
    }

    @Test
    void shouldEvictTheKeyFromCaching() {
        apiKeyService.deleteKeyByHash(hashedKey);

        assertNull(cache.get(hashedKey));
    }
}