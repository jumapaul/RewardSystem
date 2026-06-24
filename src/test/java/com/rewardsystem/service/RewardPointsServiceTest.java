package com.rewardsystem.service;

import com.rewardsystem.dto.VirtualAccountResponse;
import com.rewardsystem.entity.Points;
import com.rewardsystem.entity.VirtualAccount;
import com.rewardsystem.exception.BadRequestException;
import com.rewardsystem.exception.NotFoundException;
import com.rewardsystem.mappers.AccountMapper;
import com.rewardsystem.repository.PointsRepository;
import com.rewardsystem.repository.VirtualAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RewardPointsServiceTest {

    @Mock
    PointsRepository pointsRepository;

    @Mock
    VirtualAccountRepository virtualAccountRepository;

    @Mock
    AccountMapper accountMapper;

    @InjectMocks
    RewardPointsService underTest;

    private Points points;
    private Integer userId;
    private VirtualAccount virtualAccount;
    private VirtualAccountResponse virtualAccountResponse;

    @BeforeEach
    void setUp() {
        userId = 1;
        points = new Points(
                userId, 100, LocalDateTime.now().toString()
        );
        virtualAccount = new VirtualAccount(
                userId,
                BigDecimal.valueOf(100)
        );
        virtualAccountResponse = new VirtualAccountResponse(
                1,
                userId,
                BigDecimal.valueOf(100),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    @Test
    void shouldReturnPointsWhenAccountExists() {
        when(pointsRepository.findByUserId(userId)).thenReturn(Optional.of(points));
        Points result = underTest.checkPoints(userId);

        assertNotNull(result);
        assertEquals(100, result.getTotalPoints());
        verify(pointsRepository).findByUserId(userId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenPointsAccountDoesNotExist() {
        when(pointsRepository.findByUserId(2)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                underTest.checkPoints(2))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("No points found");
        verify(pointsRepository).findByUserId(2);
    }

    @Test
    void shouldReturnVirtualAccount() {
        when(pointsRepository.findByUserId(userId)).thenReturn(Optional.of(points));
        when(virtualAccountRepository.findByUserId(userId)).thenReturn(Optional.of(virtualAccount));
        when(virtualAccountRepository.save(any(VirtualAccount.class))).thenAnswer(invocation ->
                invocation.getArgument(0)
        );
        when(accountMapper.fromAccount(any(VirtualAccount.class))).thenReturn(virtualAccountResponse);

        VirtualAccountResponse result = underTest.redeemPoints(userId);
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(100), result.currentBalance());
        verify(pointsRepository).findByUserId(userId);
        verify(virtualAccountRepository).findByUserId(userId);
        verify(accountMapper).fromAccount(any(VirtualAccount.class));
    }

    @Test
    void shouldCreateVirtualAccountIfDoesNotExist() {
        when(pointsRepository.findByUserId(2)).thenReturn(Optional.of(points));
        when(virtualAccountRepository.findByUserId(2)).thenReturn(Optional.empty());
        when(virtualAccountRepository.save(any(VirtualAccount.class))).thenAnswer(invocation ->
                invocation.getArgument(0)
        );
        underTest.redeemPoints(2);

        // then
        ArgumentCaptor<VirtualAccount> accountCaptor = ArgumentCaptor.forClass(VirtualAccount.class);
        verify(virtualAccountRepository).save(accountCaptor.capture());
        VirtualAccount savedAccount = accountCaptor.getValue();

        assertEquals(userId, savedAccount.getUserId());
        assertEquals(BigDecimal.ZERO, savedAccount.getCurrentBalance());
    }

    @Test
    void shouldThrowBadRequestExceptionWhenPointsAreLessThan100() {
        Points lessPoints = new Points(
                userId, 50, LocalDateTime.now().toString()
        );
        when(pointsRepository.findByUserId(userId)).thenReturn(Optional.of(lessPoints));
        when(virtualAccountRepository.findByUserId(userId)).thenReturn(Optional.of(virtualAccount));

        assertThatThrownBy(() ->
                underTest.redeemPoints(userId)
        ).isInstanceOf(BadRequestException.class)
                .hasMessage("Cannot redeem points less than 100");

        verify(pointsRepository).findByUserId(userId);
    }

    @Test
    void shouldUpdateTheExistingAccountBalanceWhenAccountExists() {
        when(pointsRepository.findByUserId(userId)).thenReturn(Optional.of(points));
        when(virtualAccountRepository.findByUserId(userId)).thenReturn(Optional.of(virtualAccount));

        underTest.redeemPoints(userId);

        BigDecimal amount = virtualAccount.getCurrentBalance();

        assertEquals(BigDecimal.valueOf(126.66), amount);
        verify(virtualAccountRepository).findByUserId(userId);
    }

    @Test
    void shouldReduceTheTotalPointsToZeroAfterRedemption() {
        when(pointsRepository.findByUserId(userId)).thenReturn(Optional.of(points));
        when(virtualAccountRepository.findByUserId(userId)).thenReturn(Optional.of(virtualAccount));
        underTest.redeemPoints(userId);

        assertEquals(0, points.getTotalPoints());
        verify(pointsRepository).findByUserId(userId);
    }

    @Test
    void shouldReturnUserBalanceIfAccountExists() {
        VirtualAccountResponse response = new VirtualAccountResponse(
                virtualAccount.getId(),
                virtualAccount.getUserId(),
                virtualAccount.getCurrentBalance(),
                virtualAccount.getCreatedAt(),
                virtualAccount.getUpdateAt()
        );
        when(virtualAccountRepository.findByUserId(userId)).thenReturn(Optional.of(virtualAccount));
        when(accountMapper.fromAccount(virtualAccount)).thenReturn(response);
        VirtualAccountResponse result = underTest.getUserAccountBalance(userId);

        assertNotNull(result);
        verify(virtualAccountRepository).findByUserId(userId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenAccountDoesNotExists() {
        when(virtualAccountRepository.findByUserId(2)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                underTest.getUserAccountBalance(2)
        ).isInstanceOf(NotFoundException.class)
                .hasMessage("Account with the id not found");

        verify(virtualAccountRepository).findByUserId(2);
    }
}