package com.rewardsystem.controller;

import com.rewardsystem.dto.ApiKeyResponse;
import com.rewardsystem.dto.ApiRequestDto;
import com.rewardsystem.service.ApiKeyService;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/apiKey")
@OpenAPIDefinition(info = @Info(title = "Reward system Apis", description = "Manage and provide awards to customers",
        version = "1.0"))
public class ApiKeyController {
    private final ApiKeyService apiKeyService;

    public ApiKeyController(ApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    @PostMapping
    @ApiResponse(responseCode = "200",
            description = "Create api key response",
            content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = ApiKeyResponse.class)
            )})
    @Operation(summary = "Create key", description = "This creates a new api key for user.")
    public ResponseEntity<ApiKeyResponse> getApiKey(
            @RequestBody ApiRequestDto request
    ) {
        return ResponseEntity.ok(apiKeyService.createApiKey(request));
    }

    @DeleteMapping("/{apiKey}")
    @ApiResponse(responseCode = "200",
            description = "Delete api key response",
            content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = String.class)
            )})
    @Operation(summary = "Delete api key",
            description = "This can be used to delete corrupted or leaked api key."
    )
    public ResponseEntity<String> deleteApiKey(
            @PathVariable String apiKey
    ) {
        return ResponseEntity.ok(apiKeyService.deleteKeyByHash(apiKey));
    }
}
