package com.rewardsystem.service;

import com.rewardsystem.dto.OrderRequest;
import com.rewardsystem.entity.Orders;
import com.rewardsystem.entity.RewardOuterBoxEntity;
import com.rewardsystem.repository.OrderRepository;
import com.rewardsystem.repository.OuterBoxRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @InjectMocks
    OrderService orderService;

    @Mock
    OrderRepository orderRepository;

    @Mock
    OuterBoxRepository outerBoxRepository;

    private Orders order;
    private RewardOuterBoxEntity rewardOuterBoxEntity;
    private OrderRequest orderRequest;
    private Integer userId;


    @BeforeEach
    void setUp() {
        userId = 1;
        orderRequest = new OrderRequest(
                userId, 3, BigDecimal.valueOf(1000)
        );
        order = new Orders(
                orderRequest.userId(),
                orderRequest.totalItems(),
                orderRequest.totalAmount()
        );

        order.setCreatedAt(LocalDateTime.now());
        rewardOuterBoxEntity = new RewardOuterBoxEntity(
                order.getId(),
                order.getUserId(),
                order.getPoints(),
                order.getCreatedAt().toString()
        );
    }

    @Test
    void shouldCalculatePointsBasedOnTotalAmountForTier1() {
        OrderRequest tier1 = new OrderRequest(
                userId, 3, BigDecimal.valueOf(1000)
        );

        //return whatever is passed to save, preserving the calculated points
        when(orderRepository.save(any(Orders.class))).thenAnswer(invocation->{
            Orders savedOrder = invocation.getArgument(0);
            savedOrder.setCreatedAt(LocalDateTime.now());
            return savedOrder;
        });
        when(outerBoxRepository.save(any(RewardOuterBoxEntity.class))).thenAnswer(invocation->invocation.getArgument(0));

        Orders result = orderService.createOrder(tier1);

        assertNotNull(result);
        assertEquals(100, result.getPoints());
    }

    @Test
    void shouldCalculatePointsBasedOnTotalAmountForTier2() {
        OrderRequest tier1 = new OrderRequest(
                userId, 3, BigDecimal.valueOf(10_000)
        );

        //return whatever is passed to save, preserving the calculated points
        when(orderRepository.save(any(Orders.class))).thenAnswer(invocation->{
            Orders savedOrder = invocation.getArgument(0);
            savedOrder.setCreatedAt(LocalDateTime.now());
            return savedOrder;
        });
        when(outerBoxRepository.save(any(RewardOuterBoxEntity.class))).thenAnswer(invocation->invocation.getArgument(0));

        Orders result = orderService.createOrder(tier1);

        assertNotNull(result);
        assertEquals(1000, result.getPoints());
    }

    @Test
    void shouldCalculatePointsBasedOnTotalAmountForTier3() {
        OrderRequest tier1 = new OrderRequest(
                userId, 3, BigDecimal.valueOf(100_000)
        );

        //return whatever is passed to save, preserving the calculated points
        when(orderRepository.save(any(Orders.class))).thenAnswer(invocation->{
            Orders savedOrder = invocation.getArgument(0);
            savedOrder.setCreatedAt(LocalDateTime.now());
            return savedOrder;
        });
        when(outerBoxRepository.save(any(RewardOuterBoxEntity.class))).thenAnswer(invocation->invocation.getArgument(0));

        Orders result = orderService.createOrder(tier1);

        assertNotNull(result);
        assertEquals(10000, result.getPoints());
    }

    @Test
    void shouldCalculatePointsBasedOnTotalAmountForTier4() {
        OrderRequest tier1 = new OrderRequest(
                userId, 3, BigDecimal.valueOf(1_000_000)
        );

        //return whatever is passed to save, preserving the calculated points
        when(orderRepository.save(any(Orders.class))).thenAnswer(invocation->{
            Orders savedOrder = invocation.getArgument(0);
            savedOrder.setCreatedAt(LocalDateTime.now());
            return savedOrder;
        });
        when(outerBoxRepository.save(any(RewardOuterBoxEntity.class))).thenAnswer(invocation->invocation.getArgument(0));

        Orders result = orderService.createOrder(tier1);

        assertNotNull(result);
        assertEquals(15_000, result.getPoints());
    }

    @Test
    void shouldSaveTheOrderToDatabase() {
        when(orderRepository.save(any(Orders.class))).thenReturn(order);
        when(outerBoxRepository.save(any(RewardOuterBoxEntity.class))).thenReturn(rewardOuterBoxEntity);

        Orders result = orderService.createOrder(orderRequest);

        assertNotNull(result);
        verify(orderRepository).save(any(Orders.class));
    }

    @Test
    void shouldSaveToOuterBox() {
        when(orderRepository.save(any(Orders.class))).thenReturn(order);
        when(outerBoxRepository.save(any(RewardOuterBoxEntity.class))).thenReturn(rewardOuterBoxEntity);

        Orders result = orderService.createOrder(orderRequest);

        assertNotNull(result);
        verify(outerBoxRepository).save(any(RewardOuterBoxEntity.class));
    }
}