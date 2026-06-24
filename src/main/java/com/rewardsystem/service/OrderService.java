package com.rewardsystem.service;

import com.rewardsystem.dto.OrderRequest;
import com.rewardsystem.entity.Orders;
import com.rewardsystem.entity.RewardOuterBoxEntity;
import com.rewardsystem.repository.OrderRepository;
import com.rewardsystem.repository.OuterBoxRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OuterBoxRepository outerboxRepository;

    public OrderService(OrderRepository orderRepository, OuterBoxRepository outerboxRepository) {
        this.orderRepository = orderRepository;
        this.outerboxRepository = outerboxRepository;
    }

    public Orders createOrder(OrderRequest request) {
        Orders order = new Orders(
                request.userId(),
                request.totalItems(),
                request.totalAmount()
        );


        calculateThePoints(order);

        Orders savedOrder = orderRepository.save(order);
        saveToOuterBoxDb(savedOrder);
        return savedOrder;
    }

    private void calculateThePoints(Orders order) {
        BigDecimal totalAmount = order.getTotalAmount();
        BigDecimal tier1Down = BigDecimal.valueOf(1_000);
        BigDecimal tier1Up = BigDecimal.valueOf(10_000);
        BigDecimal tier2Down = BigDecimal.valueOf(10_000);
        BigDecimal tier2Up = BigDecimal.valueOf(100_000);
        BigDecimal tier3Down = BigDecimal.valueOf(100_000);
        BigDecimal tier3Up = BigDecimal.valueOf(1_000_000);
        if (totalAmount.compareTo(tier1Down) >= 0 && totalAmount.compareTo(tier1Up) < 0) {
            order.setPoints(100);
        } else if (totalAmount.compareTo(tier2Down) >= 0 && totalAmount.compareTo(tier2Up) < 0) {
            order.setPoints(1000);
        } else if (totalAmount.compareTo(tier3Down) >= 0 && totalAmount.compareTo(tier3Up) < 0) {
            order.setPoints(10000);
        } else {
            order.setPoints(15000);
        }
    }

    private void saveToOuterBoxDb(Orders order) {
        RewardOuterBoxEntity entity = new RewardOuterBoxEntity(
                order.getId(),
                order.getUserId(),
                order.getPoints(),
                order.getCreatedAt().toString()
        );

        outerboxRepository.save(entity);
    }
}
