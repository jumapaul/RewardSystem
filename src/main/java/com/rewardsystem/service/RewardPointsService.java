package com.rewardsystem.service;

import com.rewardsystem.dto.VirtualAccountResponse;
import com.rewardsystem.entity.Points;
import com.rewardsystem.entity.VirtualAccount;
import com.rewardsystem.exception.BadRequestException;
import com.rewardsystem.exception.NotFoundException;
import com.rewardsystem.exception.RateLimitException;
import com.rewardsystem.mappers.AccountMapper;
import com.rewardsystem.repository.PointsRepository;
import com.rewardsystem.repository.VirtualAccountRepository;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class RewardPointsService {
    private static final Logger log = LoggerFactory.getLogger(RewardPointsService.class);
    private final PointsRepository pointsRepository;
    private final VirtualAccountRepository virtualAccountRepository;
    private final AccountMapper accountMapper;

    public RewardPointsService(
            PointsRepository pointsRepository,
            VirtualAccountRepository virtualAccountRepository,
            AccountMapper accountMapper
    ) {
        this.pointsRepository = pointsRepository;
        this.virtualAccountRepository = virtualAccountRepository;
        this.accountMapper = accountMapper;
    }

    public Points checkPoints(Integer userId) {
        Points points = pointsRepository.findByUserId(userId).orElseThrow(() ->
                new NotFoundException("No points found")
        );

        log.info("----------------->: {}", points.getTotalPoints());
        return points;
    }

    @Transactional
    @RateLimiter(name = "rewardSystem", fallbackMethod = "rateLimiterFallbackMethod")
    public VirtualAccountResponse redeemPoints(Integer userId) {
        Points points = checkPoints(userId);

        VirtualAccount account = virtualAccountRepository.findByUserId(userId).orElse(null);

        if (account == null) {
            account = new VirtualAccount(points.getUserId(), BigDecimal.ZERO);
        } else {
            BigDecimal redeemedAmount = convert(points.getTotalPoints());
            account.setCurrentBalance(account.getCurrentBalance().add(redeemedAmount));
        }

        VirtualAccount virtualAccount = virtualAccountRepository.save(account);

        points.setTotalPoints(0.0);
        pointsRepository.save(points);
        return accountMapper.fromAccount(virtualAccount);
    }

    public VirtualAccountResponse getUserAccountBalance(Integer userId) {
        VirtualAccount account = virtualAccountRepository.findByUserId(userId).orElseThrow(() ->
                new NotFoundException("Account with the id not found")
        );

        return accountMapper.fromAccount(account);
    }

    private BigDecimal convert(Double points) {
        if (points < 100) throw new BadRequestException("Cannot redeem points less than 100");
        return BigDecimal.valueOf(points)
                .divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP)  // 33.33
                .multiply(new BigDecimal("0.8"))                          // still 26.664
                .setScale(2, RoundingMode.HALF_UP);
    }

    private Points rateLimiterFallbackMethod(Integer userId, Throwable throwable) {
        throw new RateLimitException("You have reached the maximum limit for today try again tomorrow");
    }
}
