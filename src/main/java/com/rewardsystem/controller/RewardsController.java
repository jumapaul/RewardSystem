package com.rewardsystem.controller;

import com.rewardsystem.dto.VirtualAccountResponse;
import com.rewardsystem.entity.Points;
import com.rewardsystem.service.RewardPointsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/rewards")
public class RewardsController {

    private final RewardPointsService service;

    public RewardsController(RewardPointsService rewardPointsService) {
        this.service = rewardPointsService;
    }

    @GetMapping("/{userId}")
    @ApiResponse(responseCode = "200",
            description = "Check points response",
            content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Points.class)
            )}
    )
    @Operation(summary = "Check available points", description = "This returns the total number of points user has")
    public ResponseEntity<Points> checkPoints(
            @Parameter(description = "Enter userId")
            @PathVariable Integer userId) {
        return ResponseEntity.ok(service.checkPoints(userId));
    }

    @ApiResponse(responseCode = "200",
            description = "Redeem points response",
            content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = VirtualAccountResponse.class)
            )}
    )
    @Operation(summary = "Redeems user points", description = "This redeems the user points")
    @GetMapping("/redeem/{userId}")
    public ResponseEntity<VirtualAccountResponse> redeemPoints(
            @PathVariable Integer userId
    ) {
        return ResponseEntity.ok(service.redeemPoints(userId));
    }

    @ApiResponse(responseCode = "200",
            description = "Get account balance response",
            content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = VirtualAccountResponse.class)
            )}
    )
    @Operation(summary = "Get the account balance", description = "This returns virtual account balance")
    @GetMapping("/balance/{userId}")
    public ResponseEntity<VirtualAccountResponse> getBalances(@PathVariable Integer userId) {
        return ResponseEntity.ok(service.getUserAccountBalance(userId));
    }
}
