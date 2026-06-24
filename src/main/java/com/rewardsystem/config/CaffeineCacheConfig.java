package com.rewardsystem.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CaffeineCacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager("apiKeys");

        cacheManager.setCaffeine(
                Caffeine.newBuilder()
                        .recordStats()
                        .maximumSize(100)
                        .expireAfterWrite(10, TimeUnit.MINUTES)
        );

        return cacheManager;
    }
}
