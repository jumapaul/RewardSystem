package com.rewardsystem.mappers;

import com.rewardsystem.dto.ApiKeyResponse;
import com.rewardsystem.dto.ApiRequestDto;
import com.rewardsystem.entity.ApiKey;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ApiKeyMappers {

    public ApiKey toApiKey(String hashKey, ApiRequestDto request) {
        return new ApiKey(
                hashKey,
                request.label(),
                LocalDateTime.now().plusDays(180),
                request.userId()
        );
    }

    public ApiKeyResponse toApiKeyResponse(ApiKey response){
        return new ApiKeyResponse(
                response.getKeyHash(),
                response.getActive(),
                response.getLabel(),
                response.getCreatedAt(),
                response.getExpiresAt(),
                response.getLastUsedAt(),
                response.getUserId()
        );
    }
}
