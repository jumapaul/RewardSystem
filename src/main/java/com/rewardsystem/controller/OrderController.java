package com.rewardsystem.controller;

import com.rewardsystem.dto.OrderRequest;
import com.rewardsystem.entity.Orders;
import com.rewardsystem.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("api/v1/order")
@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ApiResponse(responseCode = "200",
            description = "Create an order response",
            content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Orders.class)
            )}
    )
    @Operation(summary = "Creates an order", description = "Create an order and get points.",
            security = @SecurityRequirement(name = "X-API-KEY")
    )
    public ResponseEntity<Orders> createOrder(
            @RequestBody OrderRequest request
    ) {
        return ResponseEntity.ok(orderService.createOrder(request));
    }
}
