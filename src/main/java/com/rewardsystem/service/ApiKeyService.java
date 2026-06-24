package com.rewardsystem.service;

import com.rewardsystem.dto.ApiKeyResponse;
import com.rewardsystem.dto.ApiRequestDto;
import com.rewardsystem.entity.ApiKey;
import com.rewardsystem.repository.ApiKeyRepository;
import com.rewardsystem.utils.ApiKeyGenerator;
import com.rewardsystem.mappers.ApiKeyMappers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApiKeyService {

    private static final Logger log = LoggerFactory.getLogger(ApiKeyService.class);
    private final ApiKeyRepository apiKeyRepository;
    private final ApiKeyMappers apiKeyMappers;
    private final CacheManager cacheManager;

    public ApiKeyService(ApiKeyRepository apiKeyRepository, ApiKeyMappers apiKeyMappers, CacheManager cacheManager) {
        this.apiKeyRepository = apiKeyRepository;
        this.apiKeyMappers = apiKeyMappers;
        this.cacheManager = cacheManager;
    }

    @Transactional
    public ApiKeyResponse createApiKey(ApiRequestDto request) {
        revokeOldKeys(request.userId());
        String rawKey = ApiKeyGenerator.createRawKey();
        String hashKey = ApiKeyGenerator.hashKey(rawKey);

        ApiKey apiKey = apiKeyMappers.toApiKey(hashKey, request);

        return apiKeyMappers.toApiKeyResponse(save(apiKey));
    }

    public void revokeOldKeys(Integer userId) {
        apiKeyRepository.findByUserIdAndIsActiveTrue(userId).ifPresent(key -> {
            key.setActive(false);
            save(key);
            Cache cache = cacheManager.getCache("apiKeys");

            if (cache != null) {
                cache.evict(key.getKeyHash());
            } else {
                log.info("------------->Cache not found");
            }
        });
    }

    @Cacheable(value = "apiKeys", key = "#hash")
    public ApiKey findActiveByHash(String hash) {
        return apiKeyRepository.findByKeyHashAndIsActiveTrue(hash).orElse(null);
    }

    @Transactional
    public String deleteKeyByHash(String hash) {
        apiKeyRepository.deleteByKeyHash(hash);
        Cache cache = cacheManager.getCache("apiKeys");

        if (cache != null) {
            cache.evict(hash);
        }

        return "Api key successfully deleted";
    }

    public ApiKey save(ApiKey apiKey) {
        return apiKeyRepository.save(apiKey);
    }
}
